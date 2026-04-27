using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class MeetingInvitation
    {
        public Guid Id { get; set; }
        public Guid MeetingId { get; set; }
        public Meeting Meeting { get; set; } = null!;

        public Guid InvitedUserId { get; set; }
        public User InvitedUser { get; set; } = null!;

        public Guid InvitedByUserId { get; set; }
        public User InvitedByUser { get; set; } = null!;

        public MeetingInviteStatus Status { get; set; } = MeetingInviteStatus.Pending;

        public DateTimeOffset CreatedAt { get; set; }
        public DateTimeOffset? RespondedAt { get; set; }
        public string? Message { get; set; }
    }
}
