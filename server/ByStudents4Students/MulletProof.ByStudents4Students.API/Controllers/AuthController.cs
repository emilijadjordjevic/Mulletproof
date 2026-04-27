using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Config;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/auth")]
    public class AuthController : Controller
    {
        private readonly IAuthService _authService;

        public AuthController(IAuthService userService)
        {
            _authService = userService;
        }

        [HttpPost("start-registration")]
        public async Task<IActionResult> StartRegistration([FromBody] StartRegistrationRequest req)
        {
            await _authService.StartRegistrationAsync(req.Email);
            return Ok(new { message = "Verification email sent!" });
        }

        [HttpGet("verify-email")]
        public async Task<IActionResult> VerifyEmail([FromQuery] VerificationDto req)
        {
            var user = await _authService.VerifyEmailAsync(req);

            var appLink = $"mulletproof://verify-email?token={req.Token}&email={Uri.EscapeDataString(req.Email)}&userId={user.Id}";

            var htmlContent = $@"
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset='utf-8'>
            <meta name='viewport' content='width=device-width, initial-scale=1'>
            <title>Verifikacija uspešna</title>
            <style>
                body {{ font-family: sans-serif; text-align: center; padding: 40px; }}
                .btn {{ 
                    background-color: #6200EE; color: white; padding: 15px 30px; 
                    text-decoration: none; border-radius: 5px; font-weight: bold; display: inline-block; margin-top: 20px;
                }}
            </style>
        </head>
        <body>
            <h3>Email je uspešno verifikovan!</h3>
            <p>Vraćamo te u aplikaciju...</p>
            
            <a href='{appLink}' class='btn'>Otvori aplikaciju</a>

            <script>
                // Pokušaj da automatski otvoriš aplikaciju nakon učitavanja
                setTimeout(function() {{
                    window.location.href = '{appLink}';
                }}, 500);
            </script>
        </body>
        </html>";

            return Content(htmlContent, "text/html");
        }

        [HttpPost("set-password")]
        public async Task<IActionResult> SetPassword([FromBody] LoginDto req)
        {
            var res = await _authService.SetPasswordAsync(req);
            return Ok(res);
        }

        [Authorize]
        [HttpPost("complete-profile")]
        public async Task<IActionResult> CompleteProfile([FromBody] CompleteProfileDto req)
        {
            Console.WriteLine("bljef");
            var userId = User.GetUserId();
            await _authService.CompleteProfileAsync(req, userId);
            return Ok(new { message = userId }); // return userId
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginDto dto)
        {
            var response = await _authService.LoginAsync(dto);
            return Ok(response);
        }

        [HttpPost("password-reset/request")]
        public async Task<IActionResult> RequestPasswordReset([FromBody] PasswordResetRequestDto dto)
        {
            await _authService.RequestPasswordResetAsync(dto.Email);
            return Ok(new { message = "If the email exists, password reset instructions were sent." });
        }

        [HttpPost("password-reset/confirm")]
        public async Task<IActionResult> ConfirmPasswordReset([FromBody] PasswordResetConfirmDto dto)
        {
            await _authService.ResetPasswordAsync(dto);
            return Ok(new { message = "Password reset successful." });
        }

        [HttpGet("password-reset")]
        public async Task<IActionResult> PasswordResetRedirect([FromQuery] string token)
        {
            // 1. Proveri da li token uopšte postoji / nije istekao (opciono ali preporučeno)
            var isValid = await _authService.IsPasswordResetTokenValidAsync(token);

            if (!isValid)
            {
                return Content(@"
<html><body style='font-family:sans-serif;text-align:center;padding:40px;'>
<h3>Link je istekao ili nije validan</h3>
<p>Vrati se u aplikaciju i zatraži novi reset lozinke.</p>
</body></html>", "text/html");
            }

            // 2. Deep link ka aplikaciji
            var appLink = $"mulletproof://reset-password?token={token}";

            var html = $@"
<!DOCTYPE html>
<html>
<head>
<meta charset='utf-8'>
<meta name='viewport' content='width=device-width, initial-scale=1'>
<title>Reset lozinke</title>
</head>
<body style='font-family:sans-serif;text-align:center;padding:40px;'>
<h3>Otvaramo aplikaciju...</h3>
<p>Ako se aplikacija ne otvori automatski, klikni dugme ispod.</p>
 
    <a href='{appLink}' style='
        background:#ff5252;
        color:white;
        padding:14px 28px;
        text-decoration:none;
        border-radius:6px;
        font-weight:bold;
        display:inline-block;
        margin-top:20px;
    '>Otvori aplikaciju</a>
 
    <script>
        setTimeout(function() {{
            window.location.href = '{appLink}';
        }}, 500);
</script>
</body>
</html>";

            return Content(html, "text/html");
        }
    }
}