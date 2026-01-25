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
            //await _db.SaveChangesAsync();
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
            return await _db.Chats.FirstOrDefaultAsync(x => x.Id == chatId, ct);
        }

        public Task<Chat?> GetByMeetingIdAsync(Guid meetingId, CancellationToken ct = default)
        {
            return _db.Chats.FirstOrDefaultAsync(x => x.MeetingId == meetingId, ct);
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

        public async Task<List<ChatMemberInfoDto>> GetChatMembersAsync(Guid meetingId, CancellationToken ct)
        {
            return await _db.Meetings
                .Where(m => m.Id == meetingId)
                .SelectMany(m => m.Participants.Select(p => p.User))
                .Select(u => new ChatMemberInfoDto(
                    u.Id,
                    u.FirstName + " " + u.LastName,
                    u.ProfileImageUrl,
                    (int)u.Status,
                    u.StatusUpdatedAt,
                    u.Latitude,
                    u.Longitude,
                    u.IsLocationVisible,
                    u.LocationUpdatedAt
                ))
                .ToListAsync(ct);
        }
    }
}