using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using AutoMapper.Execution;

namespace MulletProof.ByStudents4Students.Application.Services.Chats
{
    public class ChatService : IChatService
    {
        private readonly IUserContext _user;
        private readonly IChatRepository _chats;
        private readonly IChatMemberRepository _memberships;

        public ChatService(IUserContext user, IChatRepository chats, IChatMemberRepository membership)
        {
            _user = user;
            _chats = chats;
            _memberships = membership;
        }
        public Task AcceptInviteAsync(Guid inviteId)
        {
            throw new NotImplementedException();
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

            return new ChatDto {Id = chat.Id, Type = (int)chat.Type, Title = chat.Title, CreatedAt = chat.CreatedAt };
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

        public Task DeclineInviteAsync(Guid inviteId)
        {
            throw new NotImplementedException();
        }

        public Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize)
        {
            throw new NotImplementedException();
        }

        public Task<ChatInviteDto> InviteAsync(Guid chatId, InviteToChatRequest req)
        {
            throw new NotImplementedException();
        }

        public Task MarkChatReadAsync(MarkChatReadRequest req)
        {
            throw new NotImplementedException();
        }

        public Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req)
        {
            throw new NotImplementedException();
        }
    }
}