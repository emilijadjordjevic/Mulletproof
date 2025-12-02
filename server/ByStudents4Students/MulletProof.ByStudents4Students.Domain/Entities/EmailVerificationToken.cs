namespace MulletProof.ByStudents4Students.Domain.Entities
{
    public class EmailVerificationToken
    {
        public Guid Id { get; set; } = Guid.NewGuid();
        public string Token { get; set; } = null!;
        public string Email { get; set; } = null!;
        public DateTime ExpiresAt { get; set; } 
        public bool IsUsed { get; set; } 
    }
}