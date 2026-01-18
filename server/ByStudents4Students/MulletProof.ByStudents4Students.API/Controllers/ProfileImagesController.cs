using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/profile-images")]
    public class ProfileImagesController : ControllerBase
    {
        private readonly IProfileImageService _profileImageService;

        public ProfileImagesController(IProfileImageService profileImageService)
        {
            _profileImageService = profileImageService;
        }

        [HttpPost("validate")]
        public async Task<IActionResult> ValidateProfileImage(IFormFile file, CancellationToken cancellationToken)
        {
            if (file is null || file.Length == 0)
                return BadRequest("File is missing");

            using var ms = new MemoryStream();
            await file.CopyToAsync(ms, cancellationToken);

            var result = await _profileImageService.ValidateAsync(
                ms.ToArray(),
                file.ContentType!,
                cancellationToken);

            return Ok(result);
        }
    }
}
