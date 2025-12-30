namespace MulletProof.ByStudents4Students.Domain.Entities.Notifications
{
    public class NotificationDevice
    {
        public Guid Id { get; set; }
        public Guid UserId { get; set; }
        public string DeviceToken { get; set; } = string.Empty;
        public string DeviceType { get; set; } = string.Empty; // iOS, Android, Web
        public DateTime RegisteredAt { get; set; }
        public DateTime? LastActiveAt { get; set; }
    }
}
