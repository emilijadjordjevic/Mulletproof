namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class MeetingUserReview
    {
        public Guid Id { get; set; } = Guid.NewGuid();

        public Guid MeetingId { get; set; }
        public Meeting Meeting { get; set; } = null!;

        public Guid ReviewerUserId { get; set; }
        public Users.User ReviewerUser { get; set; } = null!;

        public Guid ReviewedUserId { get; set; }
        public Users.User ReviewedUser { get; set; } = null!;

        public int Rating { get; set; }

        public string? Comment { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public DateTime? UpdatedAt { get; set; }
    }
}
