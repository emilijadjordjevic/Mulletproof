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
        Task DeleteAsync(UserNotification n, CancellationToken ct);

        Task DeleteBatchForUserAsync(Guid userId, List<Guid> ids, CancellationToken ct);

        Task<int> DeleteAllReadForUserAsync(Guid userId, CancellationToken ct);
        Task<bool> ExistsMeetingReminderAsync(Guid userId, Guid meetingId, int minutesBefore, string title, string body, CancellationToken ct);
        Task<int> DeleteAllForUserAsync(Guid userId, CancellationToken ct);
        Task DeleteOldMeetingNotificationsAsync(DateTimeOffset olderThanUtc, CancellationToken ct);
        Task CleanupMeetingNotificationsForUserAsync(Guid userId, DateTimeOffset nowUtc, CancellationToken ct);
    }
}