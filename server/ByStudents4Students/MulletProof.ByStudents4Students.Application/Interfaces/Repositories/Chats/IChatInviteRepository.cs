using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatInviteRepository
    {
        Task<ChatInvite?> GetByIdAsync(Guid inviteId, CancellationToken ct = default);
        Task<ChatInvite?> GetPendingInviteAsync(Guid chatId, Guid invitedUserId, CancellationToken ct = default);

        Task AddAsync(ChatInvite invite, CancellationToken ct = default);
        Task SaveChangesAsync(CancellationToken ct = default);
    }
}