using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class MeetingJoinRequest
    {
        public Guid Id { get; set; }
        public Guid MeetingId { get; set; }
        public Meeting Meeting { get; set; } = null!;

        public Guid RequesterUserId { get; set; }
        public Guid OrganizerUserId { get; set; }

        public MeetingJoinRequestStatus Status { get; set; } = MeetingJoinRequestStatus.Pending;

        public DateTimeOffset CreatedAt { get; set; }
        public DateTimeOffset? RespondedAt { get; set; }
        public string? Message { get; set; }
    }
}
