using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats
{
    public class ChatMessageRepository : IChatMessageRepository
    {
        private readonly ApplicationDbContext _db;
        public ChatMessageRepository(ApplicationDbContext db) => _db = db;
        public async Task AddAsync(ChatMessage message, CancellationToken ct)
        {
            await _db.ChatMessages.AddAsync(message);
            await _db.SaveChangesAsync();
        }

        public Task<List<ChatMessage>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct)
        {
            if (page < 1) page = 1;
            if (batchSize < 1) batchSize = 20;
            if (batchSize > 200) batchSize = 200;

            return _db.ChatMessages
                .Where(m => m.ChatId == chatId && m.DeletedAt == null)
                .OrderByDescending(m => m.CreatedAt)
                .Skip((page - 1) * batchSize)
                .Take(batchSize)
                .OrderBy(m => m.CreatedAt)
                .ToListAsync(ct);
        }

        public Task SaveChangesAsync(CancellationToken ct)
        {
            return _db.SaveChangesAsync();
        }
    }
}