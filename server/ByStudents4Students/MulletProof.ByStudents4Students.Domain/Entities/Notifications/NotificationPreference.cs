using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Notifications
{
    public class NotificationPreference
    {
        public Guid Id { get; set; }
        public Guid UserId { get; set; }
        public NotificationType NotificationType { get; set; }

        public bool EnableInApp { get; set; } = true;
        public bool EnablePush { get; set; } = true;
        public bool EnableEmail { get; set; } = false;

        public bool EnableRealtime { get; set; } = true;
        public bool EnableDigest { get; set; } = false; 
    }
}
