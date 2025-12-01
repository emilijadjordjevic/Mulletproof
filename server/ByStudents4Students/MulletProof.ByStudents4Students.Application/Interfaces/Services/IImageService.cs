using Microsoft.AspNetCore.Http;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IImageService
    {
        public Task<string> UploadImageAsync(IFormFile file);
        public Task DeleteImageAsync(string imageUrl);
    }
}