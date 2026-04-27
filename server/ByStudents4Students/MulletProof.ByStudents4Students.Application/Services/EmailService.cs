using Microsoft.Extensions.Configuration;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Config;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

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

        public async Task SendPasswordResetEmailAsync(string email, string token)
        {
            if (string.IsNullOrWhiteSpace(email))
                throw new ArgumentException("Email cannot be empty.", nameof(email));

            email = email.Trim().ToLowerInvariant();

            var baseUrl = ConfigProvider.FrontendBaseUrl.TrimEnd('/');
            var resetLink = $"{baseUrl}/api/auth/password-reset?token={token}";

            var subject = "Reset your MulletProof password";
            var logoUrl = "https://raw.githubusercontent.com/emilijadjordjevic/mulletproof-assets/main/logo-true.png";

            var htmlBody = $@"
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset='UTF-8' />
              <meta name='viewport' content='width=device-width, initial-scale=1.0' />
            </head>
            <body style='margin:0;padding:0;background-color:#2b2b2b;
                         font-family:-apple-system,BlinkMacSystemFont,""Segoe UI"",Roboto,Helvetica,Arial,sans-serif;'>

              <div style='padding:32px 16px;'>
                <div style='max-width:540px;margin:0 auto;
                            background-color:#1f1f1f;
                            border-radius:18px;
                            box-shadow:0 14px 40px rgba(0,0,0,0.45);
                            overflow:hidden;'>

                  <!-- Header -->
                  <div style='padding:32px 24px 24px;text-align:center;'>
                    <img src='{logoUrl}'
                         alt='MulletProof logo'
                         style='display:block;margin:0 auto 20px;
                                max-width:140px;width:140px;height:auto;' />

                    <h1 style='margin:0;font-size:28px;font-weight:700;
                               letter-spacing:0.4px;color:#ffffff;'>
                      MulletProof
                    </h1>

                    <p style='margin:10px 0 0;font-size:14px;color:#b5b5b5;'>
                      Resetovanje lozinke
                    </p>
                  </div>

                  <!-- Content -->
                  <div style='padding:26px 24px 30px;
                              font-size:15px;line-height:1.65;color:#e6e6e6;'>

                    <p style='margin-top:0;margin-bottom:14px;'>
                      Zdravo 👋,
                    </p>

                    <p style='margin:0 0 24px;'>
                      Primili smo zahtev za resetovanje lozinke za tvoj 
                      <strong>MulletProof</strong> nalog.
                      Klikni na dugme ispod kako bi postavio/la novu lozinku.
                    </p>

                    <div style='text-align:center;margin:28px 0 30px;'>
                      <a href='{resetLink}'
                         style='background:#ff5252;color:#ffffff;
                                text-decoration:none;padding:14px 34px;
                                border-radius:999px;font-size:15px;
                                font-weight:600;display:inline-block;'>
                        Resetuj lozinku
                      </a>
                    </div>

                    <p style='margin:0 0 8px;font-size:13px;color:#b5b5b5;'>
                      Ako dugme ne radi, kopiraj sledeći link:
                    </p>

                    <div style='background:#2b2b2b;border-radius:10px;
                                padding:12px 14px;
                                font-family:ui-monospace,Menlo,Monaco,monospace;
                                font-size:12px;word-break:break-all;
                                color:#ffd1d1;margin-bottom:18px;'>
                      {resetLink}
                    </div>

                    <p style='margin:0 0 22px;font-size:13px;color:#c7c7c7;'>
                      ⏰ Ovaj link važi <strong>30 minuta</strong>.
                    </p>

                    <div style='height:1px;background:#2f2f2f;margin:22px 0;'></div>

                    <p style='margin:0;font-size:12px;color:#9a9a9a;'>
                      Ako nisi ti poslao/la ovaj zahtev, slobodno ignoriši ovu poruku.
                      Tvoja lozinka neće biti promenjena.
                    </p>
                  </div>

                  <!-- Footer -->
                  <div style='background:#181818;padding:14px 18px;
                              text-align:center;font-size:11px;color:#7b7b7b;'>
                    © {DateTime.UtcNow.Year} MulletProof · Od studenata, za studente
                  </div>

                </div>
              </div>
            </body>
            </html>
            ";

            await _emailSender.SendAsync(email, subject, htmlBody);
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

            //var verificationLink = $"{ConfigProvider.FrontendUrl.TrimEnd('/')}?token={token}&email={Uri.EscapeDataString(email)}";
            //// http://localhost:7208/api/auth/redirect
            ///

            var baseUrl = ConfigProvider.FrontendUrl.TrimEnd('/');
            var verificationLink = $"{baseUrl}?token={token}&email={Uri.EscapeDataString(email)}";


            var subject = "Verify your MulletProof account";
            var logoUrl = "https://raw.githubusercontent.com/emilijadjordjevic/mulletproof-assets/main/logo-true.png"; // << PNG here

            var htmlBody = $@"
            <!DOCTYPE html>
            <html>
            <head>
              <meta charset='UTF-8' />
              <meta name='viewport' content='width=device-width, initial-scale=1.0' />
            </head>
            <body style='margin:0;padding:0;background-color:#2b2b2b;
                         font-family:-apple-system,BlinkMacSystemFont,""Segoe UI"",Roboto,Helvetica,Arial,sans-serif;'>
  
              <div style='padding:32px 16px;'>
                <div style='max-width:540px;margin:0 auto;
                            background-color:#1f1f1f;
                            border-radius:18px;
                            box-shadow:0 14px 40px rgba(0,0,0,0.45);
                            overflow:hidden;'>

                  <!-- Header -->
                  <div style='padding:32px 24px 24px;text-align:center;'>
                    <img src='{logoUrl}'
                         alt='MulletProof logo'
                         style='
                           display:block;
                           margin:0 auto 20px auto;
                           max-width:140px;
                           width:140px;
                           height:auto;
                         ' />

                    <h1 style='margin:0;
                               font-size:28px;
                               font-weight:700;
                               letter-spacing:0.4px;
                               color:#ffffff;'>
                      MulletProof
                    </h1>

                    <p style='margin:10px 0 0;
                              font-size:14px;
                              color:#b5b5b5;'>
                      Potvrdite svoju email adresu kako biste nastavili sa korišćenjem aplikacije
                    </p>
                  </div>

                  <!-- Content -->
                  <div style='padding:26px 24px 30px;
                              font-size:15px;
                              line-height:1.65;
                              color:#e6e6e6;'>

                    <p style='margin-top:0;margin-bottom:14px;'>
                      Zdravo 👋,
                    </p>

                    <p style='margin:0 0 24px;'>
                      Hvala ti što si se pridružio/la aplikaciji <strong>MulletProof</strong>!  
                      Klikni na dugme ispod kako bi potvrdio/la svoju email adresu i nastavio/la
                      sa korišćenjem aplikacije.
                    </p>

                    <div style='text-align:center;margin:28px 0 30px;'>
                      <a href='{verificationLink}'
                         style='background:#6f3bf5;
                                color:#ffffff;
                                text-decoration:none;
                                padding:14px 34px;
                                border-radius:999px;
                                font-size:15px;
                                font-weight:600;
                                display:inline-block;'>
                        Potvrdi email i nastavi
                      </a>
                    </div>

                    <p style='margin:0 0 8px;font-size:13px;color:#b5b5b5;'>
                      Ako dugme ne radi, kopiraj sledeći link i otvori ga u svom pregledaču:
                    </p>

                    <div style='background:#2b2b2b;
                                border-radius:10px;
                                padding:12px 14px;
                                font-family:ui-monospace,Menlo,Monaco,monospace;
                                font-size:12px;
                                word-break:break-all;
                                color:#d1d1ff;
                                margin-bottom:18px;'>
                      {verificationLink}
                    </div>

                    <p style='margin:0 0 22px;font-size:13px;color:#c7c7c7;'>
                      ⏰ Ovaj link važi <strong>24 sata</strong>.
                    </p>

                    <div style='height:1px;background:#2f2f2f;margin:22px 0;'></div>

                    <p style='margin:0;font-size:12px;color:#9a9a9a;'>
                      Ako nisi ti pokušao/la da se prijaviš ili napraviš nalog u aplikaciji MulletProof,
                      slobodno ignoriši ovu poruku.
                    </p>
                  </div>

                  <!-- Footer -->
                  <div style='background:#181818;
                              padding:14px 18px;
                              text-align:center;
                              font-size:11px;
                              color:#7b7b7b;'>
                    © {DateTime.UtcNow.Year} MulletProof · Od studenata, za studente
                  </div>

                </div>
              </div>
            </body>
            </html>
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