using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications
{
    public interface INotificationRepository
    {
        Task AddAsync(UserNotification n, CancellationToken ct);
        Task<UserNotification?> GetByIdAsync(Guid id, CancellationToken ct);
        Task<List<UserNotification>> GetForUserAsync(Guid userId, int page, int batchSize, CancellationToken ct);
        Task<int> GetUnreadCountAsync(Guid userId, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct);
        Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct);
    }
}