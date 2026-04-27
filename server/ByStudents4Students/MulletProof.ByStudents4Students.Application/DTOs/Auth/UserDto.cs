namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class UserDto
    {
        public Guid Id { get; set; }
        public string Email { get; set; } = null!;
        public string? FirstName { get; set; }
        public string? ProfileImageUrl { get; set; }
    }
}