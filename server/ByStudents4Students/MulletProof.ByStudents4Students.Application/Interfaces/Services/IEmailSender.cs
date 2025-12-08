namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IEmailSender
    {
        Task SendAsync(string to, string subject, string body);
    }
}