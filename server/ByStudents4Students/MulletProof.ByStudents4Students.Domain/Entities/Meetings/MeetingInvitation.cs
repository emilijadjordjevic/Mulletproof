using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class MeetingInvitation
    {
        public Guid Id { get; set; }
        public Guid MeetingId { get; set; }
        public Meeting Meeting { get; set; } = null!;

        public Guid InvitedUserId { get; set; }
        public Guid InvitedByUserId { get; set; }

        public MeetingInviteStatus Status { get; set; } = MeetingInviteStatus.Pending;

        public DateTimeOffset CreatedAt { get; set; }
        public DateTimeOffset? RespondedAt { get; set; }
        public string? Message { get; set; }
    }
}
