using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats
{
    public class ChatRepository : IChatRepository
    {
        private readonly ApplicationDbContext _db;
        public ChatRepository(ApplicationDbContext db) => _db = db;
        public async Task AddAsync(Chat chat, CancellationToken ct)
        {
            await _db.Chats.AddAsync(chat, ct).AsTask();
        }

        public async Task<Chat?> FindDirectChatAsync(Guid userA, Guid userB, CancellationToken ct)
        {
            return await _db.Chats
            .Where(c => c.Type == ChatType.Direct)
            .Where(c => _db.ChatMembers.Any(m => m.ChatId == c.Id && m.UserId == userA && m.LeftAt == null))
            .Where(c => _db.ChatMembers.Any(m => m.ChatId == c.Id && m.UserId == userB && m.LeftAt == null))
            .FirstOrDefaultAsync(ct);
        }

        public async Task<Chat?> GetByIdAsync(Guid chatId, CancellationToken ct)
        {
            return await _db.Chats
                .Include(c => c.Meeting)
                    .ThenInclude(m => m.Participants)
                .FirstOrDefaultAsync(c => c.Id == chatId, ct);
        }

        public Task<Chat?> GetByMeetingIdAsync(Guid meetingId, CancellationToken ct = default)
        {
            return _db.Chats
                .Include(c => c.Meeting)
                    .ThenInclude(m => m.Participants)
                .FirstOrDefaultAsync(c => c.MeetingId == meetingId, ct);
        }

        public Task SaveChangesAsync(CancellationToken ct = default)
        {
            return _db.SaveChangesAsync(ct);
        }

        public async Task DeleteByMeetingIdAsync(Guid meetingId, CancellationToken ct)
        {
            var chat = await _db.Chats
                .Include(c => c.Messages) 
                .FirstOrDefaultAsync(c => c.MeetingId == meetingId, ct);

            if (chat == null) return;


            _db.Chats.Remove(chat);
        }

        public async Task<List<ChatMessage>> GetMessagesAsync(Guid chatId, CancellationToken ct)
        {
            return await _db.ChatMessages
                .Include(m => m.SenderUser)
                .Where(m => m.ChatId == chatId && m.DeletedAt == null)
                .OrderBy(m => m.CreatedAt)
                .ToListAsync(ct);
        }

        public async Task<ChatMessage?> GetMessageAsync(Guid chatId, Guid messageId, CancellationToken ct)
        {
            return await _db.ChatMessages
                .FirstOrDefaultAsync(m => m.ChatId == chatId && m.Id == messageId, ct);
        }

        //public async Task<List<ChatMemberInfoDto>> GetChatMembersAsync(Guid meetingId, Guid chatId, CancellationToken ct)
        //{
        //    return await _db.Meetings
        //        .Where(m => m.Id == meetingId)
        //        .SelectMany(m => m.Participants.Select(p => p.UserId))
        //        .Distinct()
        //        .Join(_db.Users,
        //            userId => userId,
        //            u => u.Id,
        //            (userId, u) => u
        //        )
        //        .GroupJoin(_db.ChatMembers.Where(cm => cm.ChatId == chatId),
        //            u => u.Id,
        //            cm => cm.UserId,
        //            (u, cms) => new { u, cm = cms.FirstOrDefault() }
        //        )
        //        .Select(x => new ChatMemberInfoDto(
        //            x.u.Id,
        //            (x.u.FirstName + " " + x.u.LastName).Trim(),
        //            x.u.ProfileImageUrl,
        //            (int)x.u.Status,
        //            x.u.StatusUpdatedAt,
        //            x.u.Latitude,
        //            x.u.Longitude,
        //            x.u.IsLocationVisible,
        //            x.u.LocationUpdatedAt,
        //            x.cm!.LastReadAt
        //        ))
        //        .ToListAsync(ct);
        //}

        public async Task<List<ChatMemberInfoDto>> GetChatMembersAsync(Guid meetingId, Guid chatId, CancellationToken ct)
        {
            var query =
                from p in _db.MeetingParticipants
                where p.MeetingId == meetingId
                join u in _db.Users on p.UserId equals u.Id
                join cm in _db.ChatMembers.Where(x => x.ChatId == chatId)
                    on u.Id equals cm.UserId into cmJoin
                from cm in cmJoin.DefaultIfEmpty()
                select new ChatMemberInfoDto(
                    u.Id,
                    (u.FirstName + " " + u.LastName).Trim(),
                    u.ProfileImageUrl,
                    (int)u.Status,
                    u.StatusUpdatedAt == null ? null : new DateTimeOffset(u.StatusUpdatedAt.Value),
                    u.Latitude,
                    u.Longitude,
                    u.IsLocationVisible,
                    u.LocationUpdatedAt,
                    cm == null ? (DateTimeOffset?)null : cm.LastReadAt,
                    (int)u.PresenceStatus,
                    u.PresenceUpdatedAt,
                    u.LastSeenAt
                );

            return await query.Distinct().ToListAsync(ct);
        }
    }
}