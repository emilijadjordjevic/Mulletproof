using System.Security.Cryptography;
using System.Text;

namespace MulletProof.ByStudents4Students.Common.Helpers
{
    public static class ResetTokenHelper
    {
        public static string GenerateRawToken()
        {
            return Convert.ToHexString(RandomNumberGenerator.GetBytes(32));
        }

        public static string HashToken(string token)
        {
            using var sha = SHA256.Create();
            var bytes = Encoding.UTF8.GetBytes(token);
            return Convert.ToHexString(sha.ComputeHash(bytes));
        }
    }
}
