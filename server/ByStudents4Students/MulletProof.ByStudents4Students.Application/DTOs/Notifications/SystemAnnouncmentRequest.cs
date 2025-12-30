namespace MulletProof.ByStudents4Students.Application.DTOs.Notifications
{
    public class SystemAnnouncementRequest
    {
        public List<Guid> TargetUserIds { get; set; } = new();
        public string Title { get; set; } = string.Empty;
        public string Body { get; set; } = string.Empty;
        public string? ActionUrl { get; set; }
        public DateTime? ExpiresAt { get; set; }
    }
}
