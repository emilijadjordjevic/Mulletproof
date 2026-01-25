using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats
{
    public class ChatMessageRepository : IChatMessageRepository
    {
        private readonly ApplicationDbContext _db;
        public ChatMessageRepository(ApplicationDbContext db) => _db = db;

        public Task AddAsync(ChatMessage message, CancellationToken ct = default)
            => _db.ChatMessages.AddAsync(message, ct).AsTask();

        public Task<ChatMessage?> GetByIdAsync(Guid messageId, CancellationToken ct = default)
            => _db.ChatMessages.FirstOrDefaultAsync(m => m.Id == messageId, ct);

        public Task DeleteAsync(ChatMessage message, CancellationToken ct = default)
        {
            _db.ChatMessages.Remove(message);
            return Task.CompletedTask;
        }

        public Task<List<ChatMessage>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct = default)
        {
            if (page < 1) page = 1;
            if (batchSize < 1) batchSize = 20;
            if (batchSize > 200) batchSize = 200;

            return _db.ChatMessages
                .AsNoTracking()
                .Where(m => m.ChatId == chatId && m.DeletedAt == null)
                .OrderByDescending(m => m.CreatedAt)
                .Skip((page - 1) * batchSize)
                .Take(batchSize)
                .OrderBy(m => m.CreatedAt)
                .ToListAsync(ct);
        }

        public Task SaveChangesAsync(CancellationToken ct = default)
            => _db.SaveChangesAsync(ct);
    }
}