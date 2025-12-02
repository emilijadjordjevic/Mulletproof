namespace MulletProof.ByStudents4Students.Domain.Entities
{
    public class User
    {
        public Guid Id { get; set; } = Guid.NewGuid();

        public string FirstName { get; set; } = "Unknown";
        public string LastName { get; set; } = "Unknown";

        public string Email { get; set; } = "Unknown";
        public string Username { get; set; } = "Unknown";
        public string? PasswordHash { get; set; } = null;
        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public string? ProfileImageUrl { get; set; }
        public bool EmailConfirmed { get; set; } = false;
    }
}