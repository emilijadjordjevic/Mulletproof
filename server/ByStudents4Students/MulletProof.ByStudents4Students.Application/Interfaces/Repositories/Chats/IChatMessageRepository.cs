using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatMessageRepository
    {
        Task AddAsync(ChatMessage message, CancellationToken ct = default);
        Task<ChatMessage?> GetByIdAsync(Guid messageId, CancellationToken ct = default);
        Task DeleteAsync(ChatMessage message, CancellationToken ct = default);
        Task<List<ChatMessage>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct = default);
        Task SaveChangesAsync(CancellationToken ct = default);
    }
}