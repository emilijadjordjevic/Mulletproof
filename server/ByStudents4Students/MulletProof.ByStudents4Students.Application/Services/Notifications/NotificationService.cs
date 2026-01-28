using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;

namespace MulletProof.ByStudents4Students.Application.Services.Notifications
{
    public class NotificationService : INotificationService
    {
        private readonly INotificationRepository _repo;

        public NotificationService(INotificationRepository repo)
        {
            _repo = repo;
        }

        public async Task<List<NotificationDto>> GetMyAsync(Guid userId, int page, int batchSize, CancellationToken ct)
        {
            if (page < 1) page = 1;
            if (batchSize < 1) batchSize = 50;
            if (batchSize > 200) batchSize = 200;

            var list = await _repo.GetForUserAsync(userId, page, batchSize, ct);

            return list.Select(n => new NotificationDto(
                n.Id,
                n.Type,
                n.Title,
                n.Body,
                n.IsRead,
                n.CreatedAt,
                n.MeetingId,
                n.MeetingInviteId,
                n.ChatId,
                n.ChatMessageId,
                n.MeetingJoinRequestId
            )).ToList();
        }

        public async Task MarkReadAsync(Guid userId, Guid notificationId, CancellationToken ct)
        {
            var n = await _repo.GetByIdAsync(notificationId, ct)
                ?? throw new KeyNotFoundException("Notification not found.");

            if (n.UserId != userId)
                throw new UnauthorizedAccessException("Not your notification.");

            if (!n.IsRead)
            {
                n.IsRead = true;
                await _repo.SaveChangesAsync(ct);
            }
        }

        public Task<int> GetUnreadCountAsync(Guid userId, CancellationToken ct)
        {
            return _repo.GetUnreadCountAsync(userId, ct);
        }
    }
}
