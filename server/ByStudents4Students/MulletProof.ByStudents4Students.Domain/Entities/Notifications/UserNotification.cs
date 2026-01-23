using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Notifications
{
    public class UserNotification
    {
        public Guid Id { get; set; }

        public Guid UserId { get; set; }

        public Guid? MeetingJoinRequestId { get; set; }

        public NotificationType Type { get; set; }

        public string Title { get; set; } = string.Empty;
        public string Body { get; set; } = string.Empty;

        public bool IsRead { get; set; } = false;

        public DateTimeOffset CreatedAt { get; set; } = DateTimeOffset.UtcNow;

        public Guid? MeetingId { get; set; }
        public Guid? MeetingInviteId { get; set; }

        public Guid? ChatId { get; set; }
        public Guid? ChatMessageId { get; set; }
    }
}