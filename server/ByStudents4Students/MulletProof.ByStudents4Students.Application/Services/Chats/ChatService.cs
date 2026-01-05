using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using AutoMapper.Execution;
using System.Text.Json;

namespace MulletProof.ByStudents4Students.Application.Services.Chats
{
    public class ChatService : IChatService
    {
        private readonly IUserContext _user;
        private readonly IChatRepository _chats;
        private readonly IChatMemberRepository _memberships;
        private readonly IChatInviteRepository _invites;
        private readonly IChatMessageRepository _messages;
        private readonly IRealtimeNotifier _realtimeNotifier;

        public ChatService(IUserContext user, IChatRepository chats, IChatMemberRepository membership, IChatInviteRepository inviets, IChatMessageRepository messages, IRealtimeNotifier notifier)
        {
            _user = user;
            _chats = chats;
            _memberships = membership;
            _invites = inviets;
            _messages = messages;
            _realtimeNotifier = notifier;
        }

        public async Task AcceptInviteAsync(Guid inviteId)
        {
            var invite = await _invites.GetByIdAsync(inviteId) ?? throw new InvalidOperationException("Invite not found.");
            if (invite.InvitedUserId != _user.UserId) throw new UnauthorizedAccessException("Not your invite.");
            if (invite.Status != ChatInviteStatus.Pending) throw new InvalidOperationException("Invite is not pending.");

            invite.Status = ChatInviteStatus.Accepted;
            invite.RespondedAt = DateTime.UtcNow;

            var member = await _memberships.GetAsync(invite.ChatId, _user.UserId);
            if (member == null)
            {
                await _memberships.AddAsync(new ChatMember
                {
                    ChatId = invite.ChatId,
                    UserId = _user.UserId,
                    Role = ChatMemberRole.Member,
                    JoinedAt = DateTime.UtcNow
                });
            }
            else
            {
                member.LeftAt = null;
                member.JoinedAt = DateTime.UtcNow;
            }

            await _invites.SaveChangesAsync();
        }

        public async Task<ChatDto> CreateDirectChatAsync(CreateDirectChatRequest req)
        {
            //TODO: exception hadnling
            if (req.OtherUserId == Guid.Empty) throw new ArgumentException("OtherUserId is required.");

            var existing = await _chats.FindDirectChatAsync(_user.UserId, req.OtherUserId);
            if (existing != null)
                return new ChatDto { Id = existing.Id, Type = (int)existing.Type, Title = existing.Title, CreatedAt = existing.CreatedAt };

            var chat = new Chat
            {
                Id = Guid.NewGuid(),
                Type = ChatType.Direct,
                CreatedAt = DateTime.UtcNow
            };

            await _chats.AddAsync(chat);

            await _memberships.AddAsync(new ChatMember
            {
                ChatId = chat.Id,
                UserId = _user.UserId,
                Role = ChatMemberRole.Owner,
                JoinedAt = DateTime.UtcNow
            });

            await _memberships.AddAsync(new ChatMember
            {
                ChatId = chat.Id,
                UserId = req.OtherUserId,
                Role = ChatMemberRole.Member,
                JoinedAt = DateTime.UtcNow
            });

            return new ChatDto { Id = chat.Id, Type = (int)chat.Type, Title = chat.Title, CreatedAt = chat.CreatedAt };
        }

        public async Task<ChatDto> CreateGroupChatAsync(CreateGroupChatRequest req)
        {
            if (string.IsNullOrWhiteSpace(req.Title)) throw new ArgumentException("Title is required.");

            var chat = new Chat
            {
                Id = Guid.NewGuid(),
                Type = ChatType.Group,
                Title = req.Title.Trim(),
                CreatedAt = DateTime.UtcNow
            };

            await _chats.AddAsync(chat);

            await _memberships.AddAsync(new ChatMember
            {
                ChatId = chat.Id,
                UserId = _user.UserId,
                Role = ChatMemberRole.Owner,
                JoinedAt = DateTime.UtcNow
            });

            foreach (var uid in req.InitialMemberUserIds.Distinct())
            {
                if (uid == Guid.Empty || uid == _user.UserId) continue;

                await _memberships.AddAsync(new ChatMember
                {
                    ChatId = chat.Id,
                    UserId = uid,
                    Role = ChatMemberRole.Member,
                    JoinedAt = DateTime.UtcNow
                });
            }

            return new ChatDto { Id = chat.Id, Type = (int)chat.Type, Title = chat.Title, CreatedAt = chat.CreatedAt };
        }

        public async Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct)
        {
            var chat = new Chat
            {
                Id = Guid.NewGuid(),
                Type = ChatType.Group,
                Title = title,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meetingId
            };

            await _chats.AddAsync(chat);

            await _memberships.AddAsync(new ChatMember
            {
                ChatId = chat.Id,
                UserId = _user.UserId,
                Role = ChatMemberRole.Owner,
                JoinedAt = DateTimeOffset.UtcNow
            });

            await _chats.SaveChangesAsync(ct);

            return chat.Id;
        }

        public async Task DeclineInviteAsync(Guid inviteId)
        {
            var invite = await _invites.GetByIdAsync(inviteId) ?? throw new InvalidOperationException("Invite not found.");
            if (invite.InvitedUserId != _user.UserId) throw new UnauthorizedAccessException("Not your invite.");
            if (invite.Status != ChatInviteStatus.Pending) throw new InvalidOperationException("Invite is not pending.");

            invite.Status = ChatInviteStatus.Declined;
            invite.RespondedAt = DateTime.UtcNow;

            await _invites.SaveChangesAsync();
        }

        public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize)
        {
            var me = await _memberships.GetAsync(chatId, _user.UserId);
            if (me == null || me.LeftAt != null) throw new InvalidOperationException("Not a member of this chat.");

            var list = await _messages.GetMessagesAsync(chatId, page, batchSize);
            return list.Select(m => new ChatMessageDto { Id = m.Id, ChatId = m.ChatId, SenderUserId = m.SenderUserId, Content = m.Content, CreatedAt = m.CreatedAt }).ToList();
        }

        public async Task<ChatInviteDto> InviteAsync(Guid chatId, InviteToChatRequest req)
        {
            if (req.InvitedUserId == Guid.Empty) throw new ArgumentException("InvitedUserId is required.");

            var me = await _memberships.GetAsync(chatId, _user.UserId);
            if (me == null || me.LeftAt != null) throw new InvalidOperationException("Not a member of this chat.");

            var already = await _memberships.GetAsync(chatId, req.InvitedUserId);
            if (already != null && already.LeftAt == null) throw new InvalidOperationException("User is already in chat.");

            var pending = await _invites.GetPendingInviteAsync(chatId, req.InvitedUserId);
            if (pending != null) throw new InvalidOperationException("Invite already pending.");

            var invite = new ChatInvite
            {
                Id = Guid.NewGuid(),
                ChatId = chatId,
                InvitedUserId = req.InvitedUserId,
                InvitedByUserId = _user.UserId,
                Status = ChatInviteStatus.Pending,
                CreatedAt = DateTime.UtcNow
            };

            await _invites.AddAsync(invite);

            await _invites.SaveChangesAsync();

            var inviteDto = new ChatInviteDto { Id = invite.Id, ChatId = invite.ChatId, InvitedUserId = invite.InvitedUserId, InvitedByUserId = invite.InvitedByUserId, Status = (int)invite.Status, CreatedAt = invite.CreatedAt };

            return inviteDto;
        }

        public async Task MarkChatReadAsync(MarkChatReadRequest req)
        {
            var me = await _memberships.GetAsync(req.ChatId, _user.UserId);
            if (me == null || me.LeftAt != null) throw new InvalidOperationException("Not a member of this chat.");

            me.LastReadAt = req.ReadAt;
            await _memberships.UpdateAsync(me);
        }

        public async Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req)
        {
            if (req.ChatId == Guid.Empty) throw new ArgumentException("ChatId is required.");
            if (string.IsNullOrWhiteSpace(req.Content)) throw new ArgumentException("Content is required.");

            var me = await _memberships.GetAsync(req.ChatId, _user.UserId);
            if (me == null || me.LeftAt != null) throw new InvalidOperationException("Not a member of this chat.");

            var msg = new ChatMessage
            {
                Id = Guid.NewGuid(),
                ChatId = req.ChatId,
                SenderUserId = _user.UserId,
                Content = req.Content.Trim(),
                CreatedAt = DateTimeOffset.UtcNow
            };

            await _messages.AddAsync(msg);

            var members = await _memberships.GetMembersAsync(req.ChatId);
            var recipients = members
                .Where(m => m.LeftAt == null && m.UserId != _user.UserId)
                .Select(m => m.UserId)
                .Distinct()
                .ToList();

            var dto = new ChatMessageDto { Id = msg.Id, ChatId = msg.ChatId, SenderUserId = msg.SenderUserId, Content = msg.Content, CreatedAt = msg.CreatedAt };

            await _realtimeNotifier.NotifyChatMessageAsync(req.ChatId, dto, recipients);

            return dto;
        }
    }
}