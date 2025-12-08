using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IEmailService
    {
        Task SendVerificationEmailAsync(User user);
        Task SendVerificationEmailAsync(string email);
        Task<bool> VerifyEmailAsync(string token);
    }
}