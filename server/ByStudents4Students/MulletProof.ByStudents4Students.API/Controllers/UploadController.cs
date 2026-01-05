using Microsoft.AspNetCore.Mvc;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/uploads")]
    public class UploadController : Controller
    {
        private static readonly HashSet<string> AllowedExtensions = new(StringComparer.OrdinalIgnoreCase)
        {
            ".apk", ".zip", ".pdf"
        };

        [HttpPost("apk")]
        [RequestSizeLimit(200 * 1024 * 1024)]
        public async Task<IActionResult> UploadApk(IFormFile file, CancellationToken ct)
        {
            if (file == null || file.Length == 0)
                return BadRequest("No file uploaded.");

            var ext = Path.GetExtension(file.FileName);
            if (!AllowedExtensions.Contains(ext))
                return BadRequest("Only .apk, .zip, .pdf allowed.");

            var uploadsDir = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", "uploads");
            Directory.CreateDirectory(uploadsDir);

            var safeName = Path.GetFileName(file.FileName);
            var finalName = $"{Path.GetFileNameWithoutExtension(safeName)}_{DateTime.UtcNow:yyyyMMdd_HHmmss}{ext}";
            var fullPath = Path.Combine(uploadsDir, finalName);

            await using var stream = System.IO.File.Create(fullPath);
            await file.CopyToAsync(stream, ct);

            var url = $"{Request.Scheme}://{Request.Host}/uploads/{finalName}";
            return Ok(new { fileName = finalName, url });
        }
    }
}
