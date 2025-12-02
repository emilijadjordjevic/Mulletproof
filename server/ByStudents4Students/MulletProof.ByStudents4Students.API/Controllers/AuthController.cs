using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using Microsoft.AspNetCore.Mvc;
using Microsoft.AspNetCore.Identity.Data;
using MulletProof.ByStudents4Students.Common.Helpers; // This is REQUIRED for User.GetEmail()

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
            return Ok(new { message = "Email verified! You can now set your password." });
        }

        [HttpPost("set-password")]
        public async Task<IActionResult> SetPassword([FromBody] LoginDto req)
        {
            if (req.Password != req.Password)
                return BadRequest("Passwords do not match.");

            await _authService.SetPasswordAsync(req);
            return Ok(new { message = "Password set successfully!" });
        }

        [HttpPost("complete-profile")]
        public async Task<IActionResult> CompleteProfile([FromBody] CompleteProfileDto req)
        {
            await _authService.CompleteProfileAsync(req);
            return Ok(new { message = "Profile completed!" });
        }

        [HttpPost("upload-picture")]
        public async Task<IActionResult> UploadPicture(IFormFile image)
        {
            var email = User.GetEmail();
            var url = await _authService.UploadProfilePictureAsync(email, image);
            return Ok(new { imageUrl = url, message = "Picture uploaded! Waiting for approval." });
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginDto dto)
        {
            var response = await _authService.LoginAsync(dto);
            return Ok(response);
        }
    }
}