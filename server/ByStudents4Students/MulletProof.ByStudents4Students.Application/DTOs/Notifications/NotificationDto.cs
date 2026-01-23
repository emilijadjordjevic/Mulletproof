using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Application.DTOs.Notifications
{
    public record NotificationDto(
        Guid Id,
        NotificationType Type,
        string Title,
        string Body,
        bool IsRead,
        DateTimeOffset CreatedAt,
        Guid? MeetingId,
        Guid? MeetingInviteId,
        Guid? ChatId,
        Guid? ChatMessageId,
        Guid? MeetingJoinRequestId = null
    );
}
