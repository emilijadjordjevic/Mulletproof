namespace MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum
{
    public enum NotificationType
    {
        ChatMessage = 1,           // New message in a chat
        ChatInvite = 2,            // Invited to a chat
        EventInvite = 3,           // Invited to an event
        EventUpdate = 4,           // Event you're attending was updated
        EventReminder = 5,         // Reminder for upcoming event
        EventCancelled = 6,        // Event was cancelled
        NewPublicEvent = 7,        // New public event (time-based, ephemeral)
        SystemAnnouncement = 8     // System-wide announcements
    }
}