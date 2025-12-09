using Microsoft.Extensions.Configuration;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Config;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class EmailService : IEmailService
    {
        private readonly IVerificationRepository _verificationRepository;
        private readonly IEmailSender _emailSender;

        public EmailService(IVerificationRepository verificationRepository, IEmailSender emailSender)
        {
            _verificationRepository = verificationRepository;
            _emailSender = emailSender;
        }
        public async Task SendVerificationEmailAsync(User user)
        {
            var token = Guid.NewGuid().ToString("N");
            var record = new EmailVerificationToken
            {
                Email = user.Email,
                Token = token,
                ExpiresAt = DateTime.UtcNow.AddHours(24),
                IsUsed = false
            };

            //await _verificationRepository.AddAsync(record);
            //var frontendUrl = ConfigProvider.FrontendUrl;
            //var link = $"{frontendUrl}?token={token}&email={Uri.EscapeDataString(user.Email)}";

            //var subject = "Verify your email";
            //var body = $"Click to verify: {link}";

            //await _emailSender.SendAsync(user.Email, subject, body);
            await SendVerificationEmailAsync(user.Email);
        }

        public async Task SendVerificationEmailAsync(string email)
        {
            if (string.IsNullOrWhiteSpace(email))
                throw new ArgumentException("Email cannot be empty.", nameof(email));

            email = email.Trim().ToLowerInvariant();

            var token = Guid.NewGuid().ToString("N").Substring(0, 32); 

            var record = new EmailVerificationToken
            {
                Email = email,
                Token = token,
                ExpiresAt = DateTime.UtcNow.AddHours(24),
                IsUsed = false,
            };

            await _verificationRepository.AddAsync(record);

            //var verificationLink = $"{ConfigProvider.FrontendUrl.TrimEnd('/')}/verify-email?token={token}&email={Uri.EscapeDataString(email)}";
            
            var verificationLink = $"{ConfigProvider.FrontendUrl.TrimEnd('/')}?token={token}&email={Uri.EscapeDataString(email)}";
            // http://localhost:7208/api/auth/redirect


            var subject = "Verify your MulletProof account";
            var htmlBody = $@"
            <h2>Welcome to MulletProof!</h2>
            <p>Please verify your email by clicking the button below:</p>
            <p>
                <a href='{verificationLink}' 
                   style='display:inline-block;padding:12px 24px;background:#8B5CF6;color:white;text-decoration:none;border-radius:8px;font-weight:bold;'>
                   Verify Email Address
                </a>
            </p>
            <p>Or copy this link:<br><code>{verificationLink}</code></p>
            <p>This link expires in 24 hours.</p>
            <hr>
            <small>If you didn't request this, you can safely ignore this email.</small>
        ";

            await _emailSender.SendAsync(email, subject, htmlBody);
        }

        public async Task<bool> VerifyEmailAsync(string token)
        {
            var record = await _verificationRepository.GetByTokenAsync(token);
            if (record == null) return false;
            if (record.IsUsed) return false;
            if (record.ExpiresAt < DateTime.UtcNow) return false;

            record.IsUsed = true;     
            await _verificationRepository.UpdateAsync(record);
            return true;
        }
    } // 54-2022@pmf.kg.ac.rs
}