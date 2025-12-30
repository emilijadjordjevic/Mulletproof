namespace MulletProof.ByStudents4Students.Application.DTOs.Notifications
{
    public class SendNotificationRequest
    {
        public Guid UserId { get; set; }
        public int Type { get; set; }
        public string Title { get; set; } = string.Empty;
        public string Body { get; set; } = string.Empty;
        public string? ActionUrl { get; set; }
        public Guid? ChatId { get; set; }
        public Guid? EventId { get; set; }
        public Guid? MessageId { get; set; }
        public Guid? InviteId { get; set; }
        public DateTime? ExpiresAt { get; set; }
    }
}
