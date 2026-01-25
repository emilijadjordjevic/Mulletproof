using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Application.Services.Chats
{
    public class ChatService : IChatService
    {
        private readonly IUserContext _user;
        private readonly IUserRepository _userRepo;
        private readonly IChatRepository _chats;
        private readonly IChatMessageRepository _messages;
        private readonly IMeetingParticipantRepository _participants;
        private readonly IRealtimeNotifier _realtimeNotifier;
        private readonly INotificationRepository _notifs;

        public ChatService(IUserContext user, IChatRepository chats, IMeetingParticipantRepository meetingParticipant, IChatMessageRepository messages, IRealtimeNotifier notifier, IUserRepository userRepo, INotificationRepository notifs)
        {
            _user = user;
            _chats = chats;
            _participants = meetingParticipant;
            _messages = messages;
            _realtimeNotifier = notifier;
            _userRepo = userRepo;
            _notifs = notifs;
        }

        public async Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct)
        {
            var existing = await _chats.GetByMeetingIdAsync(meetingId, ct);
            if (existing != null) return existing.Id;

            var chat = new Chat
            {
                Id = Guid.NewGuid(),
                MeetingId = meetingId,
                Title = title,
                CreatedAt = DateTimeOffset.UtcNow
            };

            await _chats.AddAsync(chat, ct);
            await _chats.SaveChangesAsync(ct);

            return chat.Id;
        }

        //public async Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct)
        //{
        //    var chat = new Chat
        //    {
        //        Id = Guid.NewGuid(),
        //        Type = ChatType.Group,
        //        Title = title,
        //        CreatedAt = DateTimeOffset.UtcNow,
        //        MeetingId = meetingId
        //    };

        //    await _chats.AddAsync(chat);

        //    await _memberships.AddAsync(new ChatMember
        //    {
        //        ChatId = chat.Id,
        //        UserId = _user.UserId,
        //        Role = ChatMemberRole.Owner,
        //        JoinedAt = DateTimeOffset.UtcNow
        //    });

        //    await _chats.SaveChangesAsync(ct);

        //    return chat.Id;
        //}

        //public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct)
        //{
        //    await RequireMeetingParticipantAsync(chatId, ct);

        //    var list = await _messages.GetMessagesAsync(chatId, page, batchSize, ct);

        //    var senderIds = list.Select(x => x.SenderUserId).Distinct().ToList();

        //    var names = await _userRepo.GetFullNamesByIdsAsync(senderIds, ct);

        //    return list.Select(m => new ChatMessageDto
        //    {
        //        Id = m.Id,
        //        ChatId = m.ChatId,
        //        SenderUserId = m.SenderUserId,
        //        SenderName = names.TryGetValue(m.SenderUserId, out var n) ? n : "User",
        //        Content = m.Content,
        //        CreatedAt = m.CreatedAt
        //    }).ToList();
        //}

        public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct)
        {
            await RequireMeetingParticipantAsync(chatId, ct);

            var list = await _messages.GetMessagesAsync(chatId, page, batchSize, ct);

            var senderIds = list.Select(x => x.SenderUserId).Distinct().ToList();

            // returns: { userId => (fullName, profileImageUrl) }
            var userMap = await _userRepo.GetUserCardByIdsAsync(senderIds, ct);

            return list.Select(m =>
            {
                userMap.TryGetValue(m.SenderUserId, out var u);

                return new ChatMessageDto
                {
                    Id = m.Id,
                    ChatId = m.ChatId,
                    SenderUserId = m.SenderUserId,
                    SenderName = u.FullName ?? "User",
                    ProfileImageUrl = u.ProfileImageUrl,
                    Content = m.Content,
                    CreatedAt = m.CreatedAt
                };
            }).ToList();
        }


        public async Task MarkChatReadAsync(MarkChatReadRequest req, CancellationToken ct)
        {
            var chat = await _chats.GetByIdAsync(req.ChatId, ct)
                ?? throw new KeyNotFoundException("Chat not found.");

            var me = await _participants.GetAsync(chat.MeetingId, _user.UserId, ct);
            if (me == null)
                throw new InvalidOperationException("Not a participant of this meeting.");

            me.LastReadAt = req.ReadAt;
            await _participants.SaveChangesAsync(ct);
        }

        public async Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req, CancellationToken ct)
        {
            if (req.ChatId == Guid.Empty) throw new ArgumentException("ChatId is required.");
            if (string.IsNullOrWhiteSpace(req.Content)) throw new ArgumentException("Content is required.");

            var chat = await RequireMeetingParticipantAsync(req.ChatId, ct);

            var msg = new ChatMessage
            {
                Id = Guid.NewGuid(),
                ChatId = req.ChatId,
                SenderUserId = _user.UserId,
                Content = req.Content.Trim(),
                CreatedAt = DateTimeOffset.UtcNow
            };

            await _messages.AddAsync(msg, ct);
            await _messages.SaveChangesAsync(ct);

            var members = await _participants.GetActiveParticipantIdsAsync(chat.MeetingId, ct);
            var recipients = members.Where(id => id != _user.UserId).Distinct().ToList();
            //var recipients = members.Distinct().ToList();

            var myName = await _userRepo.GetFullNameByIdAsync(_user.UserId, ct);
            myName ??= _user.FullName ?? "User";

            var dto = new ChatMessageDto
            {
                Id = msg.Id,
                ChatId = msg.ChatId,
                SenderUserId = msg.SenderUserId,
                SenderName = myName,
                Content = msg.Content,
                CreatedAt = msg.CreatedAt
            };

            await _realtimeNotifier.NotifyChatMessageAsync(req.ChatId, dto, recipients);

            foreach (var userId in recipients)
            {
                var preview = dto.Content.Length > 80 ? dto.Content[..80] + "..." : dto.Content;

                var n = new UserNotification
                {
                    Id = Guid.NewGuid(),
                    UserId = userId,
                    Type = NotificationType.ChatMessage,     
                    Title = "Nova poruka",
                    Body = $"{dto.SenderName}: {preview}",
                    IsRead = false,
                    CreatedAt = DateTimeOffset.UtcNow,
                    MeetingId = chat.MeetingId,
                    ChatId = dto.ChatId,
                    ChatMessageId = dto.Id
                };

                await _notifs.AddAsync(n, ct);

                var dtoNotif = new NotificationDto(
                    n.Id, n.Type, n.Title, n.Body, n.IsRead, n.CreatedAt,
                    n.MeetingId, n.MeetingInviteId, n.ChatId, n.ChatMessageId
                );

                await _realtimeNotifier.NotifyNotificationAsync(userId, dtoNotif, ct);
            }

            await _notifs.SaveChangesAsync(ct);

            return dto;
        }

        private async Task<Chat> RequireMeetingParticipantAsync(Guid chatId, CancellationToken ct)
        {
            var chat = await _chats.GetByIdAsync(chatId, ct)
                ?? throw new KeyNotFoundException("Chat not found.");

            var me = await _participants.GetAsync(chat.MeetingId, _user.UserId, ct);
            if (me == null)
                throw new InvalidOperationException("Not a participant of this meeting.");

            return chat;
        }

        public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, CancellationToken ct)
        {
            var list = await _chats.GetMessagesAsync(chatId, ct);

            return list.Select(m => new ChatMessageDto
            {
                Id = m.Id,
                ChatId = m.ChatId,
                SenderUserId = m.SenderUserId,
                SenderName = m.SenderUser == null ? "" : (m.SenderUser.FirstName + " " + m.SenderUser.LastName).Trim(),
                ProfileImageUrl = m.SenderUser?.ProfileImageUrl,
                Content = m.Content,
                CreatedAt = m.CreatedAt
            }).ToList();
        }

        public async Task DeleteMessageAsync(Guid chatId, Guid messageId, CancellationToken ct)
        {
            var msg = await _chats.GetMessageAsync(chatId, messageId, ct)
                ?? throw new InvalidOperationException("Message not found.");

            var currentUserId = _user.UserId;

            if (msg.SenderUserId != currentUserId)
                throw new UnauthorizedAccessException("Cannot delete others' messages.");

            if (msg.DeletedAt != null)
                return;

            msg.DeletedAt = DateTimeOffset.UtcNow;
            await _chats.SaveChangesAsync(ct);

            var ev = new ChatMessageDeletedDto(chatId, messageId, msg.DeletedAt.Value);
            await _realtimeNotifier.NotifyChatMessageDeletedAsync(chatId, ev, ct);
        }

        public Task<List<ChatMemberInfoDto>> GetMembersAsync(Guid meetingId, CancellationToken ct)
            => _chats.GetChatMembersAsync(meetingId, ct);

        public Task DeleteMessageAsync(Guid meetingId, Guid messageId, Guid currentUserId, CancellationToken ct)
        {
            throw new NotImplementedException();
        }
    }
}