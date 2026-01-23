using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class MeetingParticipant
    {
        public Guid MeetingId { get; set; }
        public Meeting Meeting { get; set; } = null!;

        public Guid UserId { get; set; }
        public User User { get; set; } = null!;

        public bool IsOrganizer { get; set; }
        public DateTimeOffset JoinedAt { get; set; }
        public DateTimeOffset? LastReadAt { get; set; }
    }
}