using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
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
            await _authService.VerifyEmailAsync(req);
            var appLink = $"mulletproof://verify-email?token={req.Token}&email={Uri.EscapeDataString(req.Email)}";
            return Redirect(appLink);

            //return Ok(new { message = "Email verified! You can now set your password." });
        }

        //[HttpGet("redirect")]
        //public IActionResult RedirectToApp([FromQuery] string token, [FromQuery] string email)
        //{
        //    // Redirect to the custom URI scheme
        //    var appLink = $"mulletproof://verify-email?token={token}&email={Uri.EscapeDataString(email)}";
        //    return Redirect(appLink);
        //}


        [HttpPost("set-password")]
        public async Task<IActionResult> SetPassword([FromBody] LoginDto req)
        {
            //if (req.Password != req.Password)
            //    return BadRequest("Passwords do not match.");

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
    }
}