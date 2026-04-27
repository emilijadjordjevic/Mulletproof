using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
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
        private readonly IMeetingRepository _meetings;
        private readonly IChatMemberRepository _chatMembers;

        public ChatService(
            IUserContext user,
            IChatRepository chats,
            IMeetingParticipantRepository meetingParticipant,
            IChatMessageRepository messages,
            IRealtimeNotifier notifier,
            IUserRepository userRepo,
            INotificationRepository notifs,
            IMeetingRepository meetings,
            IChatMemberRepository chatMembers)
        {
            _user = user;
            _chats = chats;
            _participants = meetingParticipant;
            _messages = messages;
            _realtimeNotifier = notifier;
            _userRepo = userRepo;
            _notifs = notifs;
            _meetings = meetings;
            _chatMembers = chatMembers;
        }

        public async Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct = default)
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

        public async Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct = default)
        {
            await RequireMeetingParticipantAsync(chatId, ct);

            var list = await _messages.GetMessagesAsync(chatId, page, batchSize, ct);
            var senderIds = list.Select(x => x.SenderUserId).Distinct().ToList();

            var userMap = await _userRepo.GetUserCardByIdsAsync(senderIds, ct);

            await MarkChatReadAsync(new MarkChatReadRequest
            {
                ChatId = chatId,
                ReadAt = DateTimeOffset.UtcNow
            }, ct);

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
                    CreatedAt = m.CreatedAt,
                    EditedAt = m.EditedAt,
                    DeletedAt = m.DeletedAt
                };
            }).ToList();
        }

        public async Task MarkChatReadAsync(MarkChatReadRequest req, CancellationToken ct = default)
        {
            var chat = await _chats.GetByIdAsync(req.ChatId, ct)
                ?? throw new KeyNotFoundException("Chat not found.");

            var me = await _participants.GetAsync(chat.MeetingId, _user.UserId, ct);
            if (me == null)
                throw new InvalidOperationException("Not a participant of this meeting.");

            var readAt = req.ReadAt == default ? DateTimeOffset.UtcNow : req.ReadAt;

            var cm = await _chatMembers.GetAsync(req.ChatId, _user.UserId, ct);

            if (cm == null)
            {
                cm = new ChatMember
                {
                    ChatId = req.ChatId,
                    UserId = _user.UserId,
                    Role = ChatMemberRole.Member,
                    JoinedAt = DateTimeOffset.UtcNow,
                    LastReadAt = readAt,
                    LeftAt = null
                };

                await _chatMembers.AddAsync(cm, ct);
                await _chatMembers.SaveChangesAsync(ct);
                return;
            }

            cm.LastReadAt = readAt;
            await _chatMembers.UpdateAsync(cm, ct);
            await _chatMembers.SaveChangesAsync(ct);
        }


        public async Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req, CancellationToken ct = default)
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

            await EnsureChatMemberExists(req.ChatId, _user.UserId, ct);
            foreach (var rid in recipients)
                await EnsureChatMemberExists(req.ChatId, rid, ct);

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

        //public async Task<List<ChatMemberInfoDto>> GetMembersAsync(Guid chatId, Guid requesterUserId, CancellationToken ct = default)
        //{
        //    var chat = await _chats.GetByIdAsync(chatId, ct)
        //        ?? throw new KeyNotFoundException("Chat not found.");

        //    var me = await _participants.GetAsync(chat.MeetingId, requesterUserId, ct);
        //    if (me == null)
        //        throw new UnauthorizedAccessException("Not a participant of this meeting.");

        //    var participantIds = await _participants.GetActiveParticipantIdsAsync(chat.MeetingId, ct);

        //    var cms = await _chatMembers.GetMembersAsync(chatId, ct);
        //    var cmMap = cms.ToDictionary(x => x.UserId, x => x);

        //    var users = await _userRepo.GetByIdsAsync(participantIds, ct); // you must have this or add it
        //    var userMap = users.ToDictionary(x => x.Id, x => x);

        //    var result = new List<ChatMemberInfoDto>(participantIds.Count);

        //    foreach (var uid in participantIds)
        //    {
        //        userMap.TryGetValue(uid, out var u);
        //        cmMap.TryGetValue(uid, out var cm);

        //        var fullName = u == null ? "User" : $"{u.FirstName} {u.LastName}".Trim();
        //        if (string.IsNullOrWhiteSpace(fullName)) fullName = u?.Email ?? "User";

        //        result.Add(new ChatMemberInfoDto(
        //            UserId: uid,
        //            FullName: fullName,
        //            ProfileImageUrl: u?.ProfileImageUrl,
        //            Status: (int)(u?.Status ?? 0),
        //            StatusUpdatedAt: u?.StatusUpdatedAt == null ? null : new DateTimeOffset(u.StatusUpdatedAt.Value),
        //            Latitude: u?.Latitude,
        //            Longitude: u?.Longitude,
        //            IsLocationVisible: u?.IsLocationVisible ?? false,
        //            LocationUpdatedAt: u?.LocationUpdatedAt,
        //            LastReadAt: cm?.LastReadAt
        //        ));
        //    }

        //    return result;
        //}

        public async Task<List<ChatMemberInfoDto>> GetMembersAsync(Guid chatId, Guid requesterUserId, CancellationToken ct = default)
        {
            var chat = await _chats.GetByIdAsync(chatId, ct)
                ?? throw new KeyNotFoundException("Chat not found.");

            var me = await _participants.GetAsync(chat.MeetingId, requesterUserId, ct);
            if (me == null)
                throw new UnauthorizedAccessException("Not a participant of this meeting.");

            return await _chats.GetChatMembersAsync(chat.MeetingId, chatId, ct);
        }

        //public async Task DeleteMessageAsync(Guid chatId, Guid messageId, Guid requesterUserId, CancellationToken ct = default)
        //{
        //    var msg = await _chats.GetMessageAsync(chatId, messageId, ct)
        //        ?? throw new KeyNotFoundException("Message not found.");

        //    if (msg.SenderUserId != requesterUserId)
        //        throw new UnauthorizedAccessException("Only sender can delete.");

        //    if (msg.DeletedAt != null)
        //        return;

        //    msg.DeletedAt = DateTimeOffset.UtcNow;
        //    await _chats.SaveChangesAsync(ct);

        //    var chat = await _chats.GetByIdAsync(chatId, ct)
        //        ?? throw new KeyNotFoundException("Chat not found.");

        //    var meeting = await _meetings.GetByIdAsync(chat.MeetingId, ct);
        //    if (meeting == null) return;

        //    var targets = meeting.Participants.Select(p => p.UserId).Distinct().ToList();
        //    var dto = new ChatMessageDeletedDto(chatId, messageId, msg.DeletedAt.Value);

        //    foreach (var u in targets)
        //        await _realtimeNotifier.NotifyChatMessageDeletedAsync(u, dto, ct);
        //}

        public async Task DeleteMessageAsync(Guid chatId, Guid messageId, Guid requesterUserId, CancellationToken ct = default)
        {
            var msg = await _chats.GetMessageAsync(chatId, messageId, ct)
                ?? throw new KeyNotFoundException("Message not found.");

            if (msg.SenderUserId != requesterUserId)
                throw new UnauthorizedAccessException("Only sender can delete.");

            if (msg.DeletedAt != null)
                return;

            msg.DeletedAt = DateTimeOffset.UtcNow;
            await _chats.SaveChangesAsync(ct);

            var dto = new ChatMessageDeletedDto(chatId, messageId, msg.DeletedAt.Value);
            await _realtimeNotifier.NotifyChatMessageDeletedAsync(chatId, dto, ct);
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

        private async Task EnsureChatMemberExists(Guid chatId, Guid userId, CancellationToken ct)
        {
            var cm = await _chatMembers.GetAsync(chatId, userId, ct);
            if (cm != null) return;

            await _chatMembers.AddAsync(new ChatMember
            {
                ChatId = chatId,
                UserId = userId,
                Role = ChatMemberRole.Member,
                JoinedAt = DateTimeOffset.UtcNow,
                LeftAt = null,
                LastReadAt = DateTimeOffset.UtcNow
            }, ct);

            await _chatMembers.SaveChangesAsync(ct);
        }

        public async Task<ChatMessageDto> EditMessageAsync(Guid chatId, Guid messageId, Guid requesterUserId, string newContent, CancellationToken ct = default)
        {
            if (string.IsNullOrWhiteSpace(newContent))
                throw new ArgumentException("Content is required.");

            var msg = await _chats.GetMessageAsync(chatId, messageId, ct)
                ?? throw new KeyNotFoundException("Message not found.");

            if (msg.DeletedAt != null)
                throw new InvalidOperationException("Message is deleted.");

            if (msg.SenderUserId != requesterUserId)
                throw new UnauthorizedAccessException("Only sender can edit.");

            var trimmed = newContent.Trim();
            if (trimmed == msg.Content)
            {
                // no-op; still return current state
            }
            else
            {
                msg.Content = trimmed;
                msg.EditedAt = DateTimeOffset.UtcNow;
                await _chats.SaveChangesAsync(ct);
            }

            var chat = await _chats.GetByIdAsync(chatId, ct)
                ?? throw new KeyNotFoundException("Chat not found.");

            var meeting = await _meetings.GetByIdAsync(chat.MeetingId, ct);
            if (meeting == null)
                throw new KeyNotFoundException("Meeting not found.");

            var targets = meeting.Participants.Select(p => p.UserId).Distinct().ToList();

            var myName = await _userRepo.GetFullNameByIdAsync(msg.SenderUserId, ct);
            myName ??= _user.FullName ?? "User";

            var dto = new ChatMessageDto
            {
                Id = msg.Id,
                ChatId = msg.ChatId,
                SenderUserId = msg.SenderUserId,
                SenderName = myName,
                Content = msg.Content,
                CreatedAt = msg.CreatedAt,
                EditedAt = msg.EditedAt,
                DeletedAt = msg.DeletedAt
            };

            await _realtimeNotifier.NotifyChatMessageEditedAsync(chatId, dto, ct);
            return dto;
        }
    }
}