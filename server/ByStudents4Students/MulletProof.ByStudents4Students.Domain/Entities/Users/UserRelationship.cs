namespace MulletProof.ByStudents4Students.Domain.Entities.Users
{
    public class UserRelationship
    {
        public Guid Id { get; set; } = Guid.NewGuid();

        public Guid SourceUserId { get; set; }
        public User SourceUser { get; set; } = null!;

        public Guid TargetUserId { get; set; }
        public User TargetUser { get; set; } = null!;

        public UserRelationshipType Type { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
    }
}
