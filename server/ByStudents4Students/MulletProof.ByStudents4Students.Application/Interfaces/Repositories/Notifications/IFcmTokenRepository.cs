namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications
{
    public interface IFcmTokenRepository
    {
        Task<List<string>> GetActiveTokensForUserAsync(Guid userId, CancellationToken ct = default);
        Task UpsertTokenAsync(Guid userId, string token, CancellationToken ct = default);
        Task DeactivateTokenAsync(string token, CancellationToken ct = default);
        Task SaveChangesAsync(CancellationToken ct = default);
    }
}