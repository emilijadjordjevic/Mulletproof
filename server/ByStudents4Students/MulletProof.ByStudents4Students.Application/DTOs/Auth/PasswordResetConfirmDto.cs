namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class PasswordResetConfirmDto
    {
        public string Token { get; set; } = null!;
        public string NewPassword { get; set; } = null!;
    }
}
