using Microsoft.AspNetCore.Http;

namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class UploadProfilePicRequest
    {
        IFormFile Image { get; set; } = null!;
    }
}
