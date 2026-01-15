using MulletProof.ByStudents4Students.Application.DTOs.Notifications;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications
{
    public interface INotificationService
    {
        Task<List<NotificationDto>> GetMyAsync(Guid userId, int page, int batchSize, CancellationToken ct);
        Task MarkReadAsync(Guid userId, Guid notificationId, CancellationToken ct);

        Task<int> GetUnreadCountAsync(Guid userId, CancellationToken ct);
    }
}
