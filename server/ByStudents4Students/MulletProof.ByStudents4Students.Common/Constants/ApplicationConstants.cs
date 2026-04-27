namespace MulletProof.ByStudents4Students.Common.Constants
{
    public static class ApplicationConstants
    {
        public static readonly string[] AllowedExtensions = { ".jpg", ".jpeg", ".png", ".gif" };
        public const long MaxFileSize = 5 * 1024 * 1024;
        public static readonly HashSet<string> AllowedTypes =
            new(StringComparer.OrdinalIgnoreCase)
            {
            "city", "town", "village", "municipality", "suburb", "hamlet"
            };
    }
}