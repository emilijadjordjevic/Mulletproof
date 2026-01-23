using Microsoft.EntityFrameworkCore;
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

    }
}