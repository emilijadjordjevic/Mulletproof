using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    public class ApkController : ControllerBase
    {
        [HttpGet("/apk")]
        [AllowAnonymous]
        public IActionResult DownloadLatestApk()
        {
            var path = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", "uploads", "apk", "latest.apk");
            if (!System.IO.File.Exists(path))
                return NotFound("No APK uploaded yet.");

            return PhysicalFile(
                path,
                "application/vnd.android.package-archive",
                fileDownloadName: "MulletProof-latest.apk"
            );
        }
    }
}