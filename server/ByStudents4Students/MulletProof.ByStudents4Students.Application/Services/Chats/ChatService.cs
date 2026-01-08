using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using AutoMapper.Execution;
using System.Text.Json;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;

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

        public ChatService(IUserContext user, IChatRepository chats, IMeetingParticipantRepository meetingParticipant, IChatMessageRepository messages, IRealtimeNotifier notifier, IUserRepository userRepo)
        {
            _user = user;
            _chats = chats;
            _participants = meetingParticipant;
            _messages = messages;
            _realtimeNotifier = notifier;
            _userRepo = userRepo;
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

        public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct)
        {
            await RequireMeetingParticipantAsync(chatId, ct);

            var list = await _messages.GetMessagesAsync(chatId, page, batchSize, ct);

            var senderIds = list.Select(x => x.SenderUserId).Distinct().ToList();

            var names = await _userRepo.GetFullNamesByIdsAsync(senderIds, ct);

            return list.Select(m => new ChatMessageDto
            {
                Id = m.Id,
                ChatId = m.ChatId,
                SenderUserId = m.SenderUserId,
                SenderName = names.TryGetValue(m.SenderUserId, out var n) ? n : "User",
                Content = m.Content,
                CreatedAt = m.CreatedAt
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
    }
}