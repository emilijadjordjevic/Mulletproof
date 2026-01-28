using System.Text.Json;
using Microsoft.AspNetCore.Mvc;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/uploads")]
    public class UploadController : ControllerBase
    {
        private static readonly HashSet<string> AllowedExtensions = new(StringComparer.OrdinalIgnoreCase)
        {
            ".apk", ".zip", ".pdf"
        };

        public record LatestApkDto(string FileName, DateTimeOffset UploadedAt, long SizeBytes);

        [HttpPost("apk")]
        [RequestSizeLimit(200 * 1024 * 1024)]
        public async Task<IActionResult> UploadApk(IFormFile file, CancellationToken ct)
        {
            if (file == null || file.Length == 0)
                return BadRequest("No file uploaded.");

            var ext = Path.GetExtension(file.FileName);
            if (!AllowedExtensions.Contains(ext))
                return BadRequest("Only .apk, .zip, .pdf allowed.");

            var root = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot");
            var uploadsDir = Path.Combine(root, "uploads");
            Directory.CreateDirectory(uploadsDir);

            var safeName = Path.GetFileName(file.FileName);
            var finalName = $"{Path.GetFileNameWithoutExtension(safeName)}_{DateTime.UtcNow:yyyyMMdd_HHmmss}{ext}";
            var fullPath = Path.Combine(uploadsDir, finalName);

            await using (var stream = System.IO.File.Create(fullPath))
            {
                await file.CopyToAsync(stream, ct);
            }

            var relativeUrl = $"/uploads/{finalName}";

            string? latestUrl = null;
            string? latestPage = null;

            if (string.Equals(ext, ".apk", StringComparison.OrdinalIgnoreCase))
            {
                var apkDir = Path.Combine(uploadsDir, "apk");
                Directory.CreateDirectory(apkDir);

                var latestApkPath = Path.Combine(apkDir, "latest.apk");
                var latestMetaPath = Path.Combine(apkDir, "latest.json");

                System.IO.File.Copy(fullPath, latestApkPath, overwrite: true);

                var meta = new LatestApkDto(
                    FileName: finalName,
                    UploadedAt: DateTimeOffset.UtcNow,
                    SizeBytes: file.Length
                );

                await System.IO.File.WriteAllTextAsync(
                    latestMetaPath,
                    JsonSerializer.Serialize(meta),
                    ct
                );

                foreach (var f in Directory.GetFiles(uploadsDir, "*.apk"))
                {
                    if (string.Equals(f, fullPath, StringComparison.OrdinalIgnoreCase))
                        continue;

                    try { System.IO.File.Delete(f); }
                    catch { /* ignore */ }
                }

                latestUrl = "/apk";
                latestPage = "/apk.html";
            }

            return Ok(new
            {
                fileName = finalName,
                url = relativeUrl,
                latestUrl,
                latestPage
            });
        }

        [HttpGet("apk/latest")]
        public IActionResult GetLatestApkMeta()
        {
            var metaPath = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", "uploads", "apk", "latest.json");
            if (!System.IO.File.Exists(metaPath))
                return NotFound("No APK uploaded yet.");

            var json = System.IO.File.ReadAllText(metaPath);
            return Content(json, "application/json");
        }
    }
}
