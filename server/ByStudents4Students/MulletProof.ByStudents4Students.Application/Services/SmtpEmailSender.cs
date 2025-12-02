using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Config;
using System.Net;
using System.Net.Mail;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class SmtpEmailSender : IEmailSender
    {
        public async Task SendAsync(string to, string subject, string body)
        {
            using var smtp = new SmtpClient(ConfigProvider.SmtpHost, ConfigProvider.SmtpPort)
            {
                Credentials = new NetworkCredential(ConfigProvider.SmtpUser, ConfigProvider.SmtpPass),
                EnableSsl = true
            };

            var msg = new MailMessage(ConfigProvider.SmtpUser, to, subject, body) { IsBodyHtml = true };
            await smtp.SendMailAsync(msg);
        }
    }
}