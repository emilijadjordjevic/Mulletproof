using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Notifications
{
    public class NotificationRepository : INotificationRepository
    {
        private readonly ApplicationDbContext _db;
        public NotificationRepository(ApplicationDbContext db) => _db = db;

        public Task AddAsync(UserNotification n, CancellationToken ct)
            => _db.Notifications.AddAsync(n, ct).AsTask();

        public Task<UserNotification?> GetByIdAsync(Guid id, CancellationToken ct)
            => _db.Notifications.FirstOrDefaultAsync(x => x.Id == id, ct);

        public async Task<List<UserNotification>> GetForUserAsync(Guid userId, int page, int batchSize, CancellationToken ct)
        {
            if (page < 1) page = 1;
            if (batchSize < 1) batchSize = 50;

            return await _db.Notifications
                .AsNoTracking()
                .Where(x => x.UserId == userId)
                .OrderByDescending(x => x.CreatedAt)
                .Skip((page - 1) * batchSize)
                .Take(batchSize)
                .ToListAsync(ct);
        }

        public Task<int> GetUnreadCountAsync(Guid userId, CancellationToken ct)
        {
            return _db.Notifications.CountAsync(x => x.UserId == userId && !x.IsRead, ct);
        }

        public Task SaveChangesAsync(CancellationToken ct) => _db.SaveChangesAsync(ct);

        public async Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct)
        {
            var notifs = await _db.Notifications
                .Where(n => n.MeetingId == meetingId
                         || (n.MeetingInviteId != null && _db.MeetingInvitations.Any(i => i.Id == n.MeetingInviteId && i.MeetingId == meetingId))
                         || (n.ChatId != null && _db.Chats.Any(c => c.Id == n.ChatId && c.MeetingId == meetingId)))
                .ToListAsync(ct);

            _db.Notifications.RemoveRange(notifs);
        }

        public Task DeleteAsync(UserNotification n, CancellationToken ct)
        {
            _db.Notifications.Remove(n);
            return Task.CompletedTask;
        }

        public async Task DeleteBatchForUserAsync(Guid userId, List<Guid> ids, CancellationToken ct)
        {
            await _db.Notifications
                .Where(x => x.UserId == userId && ids.Contains(x.Id))
                .ExecuteDeleteAsync(ct);
        }

        public async Task<int> DeleteAllReadForUserAsync(Guid userId, CancellationToken ct)
        {
            return await _db.Notifications
                .Where(x => x.UserId == userId && x.IsRead)
                .ExecuteDeleteAsync(ct);
        }

        public async Task<int> DeleteAllForUserAsync(Guid userId, CancellationToken ct)
        {
            return await _db.Notifications
                .Where(x => x.UserId == userId)
                .ExecuteDeleteAsync(ct);
        }

        public async Task<bool> ExistsMeetingReminderAsync(Guid userId, Guid meetingId, int minutesBefore, string title, string body, CancellationToken ct)
        {
            var since = DateTimeOffset.UtcNow.AddHours(-6);

            return await _db.Notifications.AnyAsync(n =>
                n.UserId == userId &&
                n.MeetingId == meetingId &&
                n.Type == NotificationType.MeetingReminder &&
                n.Title == title &&
                n.Body == body &&
                n.CreatedAt >= since,
                ct);
        }

        public async Task DeleteOldMeetingNotificationsAsync(DateTimeOffset olderThanUtc, CancellationToken ct)
        {
            await _db.Notifications
                .Where(n => n.MeetingId != null && n.CreatedAt < olderThanUtc)
                .ExecuteDeleteAsync(ct);
        }

        public async Task CleanupMeetingNotificationsForUserAsync(Guid userId, DateTimeOffset nowUtc, CancellationToken ct)
        {
            await _db.Notifications
                .Where(n => n.UserId == userId && n.MeetingId != null)
                .Where(n => !_db.Meetings.Any(m => m.Id == n.MeetingId))
                .ExecuteDeleteAsync(ct);

            await _db.Notifications
                .Where(n => n.UserId == userId && n.MeetingId != null)
                .Join(
                    _db.Meetings,
                    n => n.MeetingId!,
                    m => m.Id,
                    (n, m) => new { n, m }
                )
                .Where(x =>
                    x.m.StartsAt
                    .AddMinutes(x.m.DurationMinutes == 0 ? 60 : x.m.DurationMinutes)
                    <= nowUtc
                )
                .Select(x => x.n)
                .ExecuteDeleteAsync(ct);
        }
    }
}