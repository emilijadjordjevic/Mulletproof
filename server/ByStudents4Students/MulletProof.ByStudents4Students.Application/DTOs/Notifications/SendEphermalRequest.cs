namespace MulletProof.ByStudents4Students.Application.DTOs.Notifications
{
    public class SendEphemeralRequest
    {
        public List<Guid> UserIds { get; set; } = new();
        public int Type { get; set; }
        public string Title { get; set; } = string.Empty;
        public string Body { get; set; } = string.Empty;
        public string? ActionUrl { get; set; }
        public Guid? EventId { get; set; }
    }
}
