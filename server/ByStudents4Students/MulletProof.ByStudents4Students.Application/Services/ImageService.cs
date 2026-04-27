using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Constants;
using MulletProof.ByStudents4Students.Common.Helpers;
using Microsoft.AspNetCore.Http;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class ImageService : IImageService
    {
        private const string FolderName = "uploads";
        private readonly string _folderPath;
        public ImageService()
        {
            _folderPath = Path.Combine(Directory.GetCurrentDirectory(), "wwwroot", FolderName);
        }

        public Task DeleteImageAsync(string imageUrl)
        {
            if (string.IsNullOrWhiteSpace(imageUrl))
                return Task.CompletedTask;

            var fileName = Path.GetFileName(imageUrl);
            var filePath = FileHelper.CombinePath(_folderPath, fileName);

            if (File.Exists(filePath))
                File.Delete(filePath);

            return Task.CompletedTask;
        }

        public async Task<string> UploadImageAsync(IFormFile file)
        {
            FileHelper.ValidateImageFile(
            file,
            ApplicationConstants.AllowedExtensions,
            ApplicationConstants.MaxFileSize);

            var fileName = FileHelper.GenerateUniqueFileName(file);
            var filePath = FileHelper.CombinePath(_folderPath, fileName);

            await using var stream = new FileStream(filePath, FileMode.Create);
            await file.CopyToAsync(stream);

            return FileHelper.ToRelativeUploadUrl(fileName);
        }
    }
}