using Microsoft.AspNetCore.Http;

namespace MulletProof.ByStudents4Students.Common.Helpers
{
    public static class FileHelper
    {
        public static readonly string[] DefaultImageExtensions = { ".jpg", ".jpeg", ".png", ".gif" };
        public const long DefaultMaxFileSize = 5 * 1024 * 1024;

        public static void EnsureFolderExists(string folderPath)
        {
            if (string.IsNullOrWhiteSpace(folderPath))
                throw new ArgumentException("Folder path is required.", nameof(folderPath));

            if (!Directory.Exists(folderPath))
                Directory.CreateDirectory(folderPath);
        }

        public static void ValidateImageFile(IFormFile file, string[]? allowedExtensions = null, long? maxFileSize = null)
        {
            if (file == null || file.Length == 0)
                throw new Exception("No file uploaded.");

            var max = maxFileSize ?? DefaultMaxFileSize;
            if (file.Length > max)
                throw new Exception($"File size exceeds {max} bytes limit.");

            var ext = SafeExtension(file);
            var allowed = allowedExtensions ?? DefaultImageExtensions;
            if (!allowed.Contains(ext))
                throw new Exception($"Invalid file type. Only {string.Join(", ", allowed)} allowed.");
        }

        public static string GenerateUniqueFileName(IFormFile file)
        {
            var ext = SafeExtension(file);
            return $"{Guid.NewGuid()}{ext}";
        }

        public static string SafeExtension(IFormFile? file)
        {
            var name = file?.FileName ?? string.Empty;
            var ext = Path.GetExtension(name);
            return string.IsNullOrEmpty(ext) ? string.Empty : ext.ToLowerInvariant();
        }

        public static string CombinePath(params string[] parts) => Path.Combine(parts);

        public static string ToRelativeUploadUrl(string fileName) => $"/uploads/{fileName}";
    }
}