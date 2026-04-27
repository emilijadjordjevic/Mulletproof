using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Event
{
    public class UserEvent
    {
        public Guid UserId { get; set; }
        public User User { get; set; } = null!;

        public Guid EventId { get; set; }
        public Event Event { get; set; } = null!;

        public DateTime JoinedAt { get; set; } = DateTime.UtcNow;

        public bool? WasUseful { get; set; }
    }
}
