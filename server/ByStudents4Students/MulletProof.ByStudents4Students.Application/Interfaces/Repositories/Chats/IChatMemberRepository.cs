using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatMemberRepository
    {
        Task<ChatMember?> GetAsync(Guid chatId, Guid userId, CancellationToken ct = default);
        Task<List<ChatMember>> GetMembersAsync(Guid chatId, CancellationToken ct = default);

        Task AddAsync(ChatMember member, CancellationToken ct = default);
        Task UpdateAsync(ChatMember member, CancellationToken ct = default);
        Task SaveChangesAsync(CancellationToken ct);
    }
}