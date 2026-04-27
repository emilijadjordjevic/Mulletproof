using MulletProof.ByStudents4Students.Domain.Entities;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IVerificationRepository
    {
        Task AddAsync(EmailVerificationToken token);
        Task<EmailVerificationToken?> GetByTokenAsync(string token);
        Task UpdateAsync(EmailVerificationToken token);
        Task<EmailVerificationToken?> GetLatestByEmailAsync(string email);
    }
}