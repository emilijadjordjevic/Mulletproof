using MulletProof.ByStudents4Students.Domain.Entities;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IPasswordResetTokenRepository
    {
        Task AddAsync(PasswordResetToken token);
        Task<PasswordResetToken?> GetByTokenHashAsync(string tokenHash);
        Task InvalidateAllForUserAsync(Guid userId);
        Task UpdateAsync(PasswordResetToken token);
    }
}
