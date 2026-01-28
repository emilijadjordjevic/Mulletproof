using MulletProof.ByStudents4Students.Application.DTOs.Chats;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.DTOs.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IRealtimeNotifier
    {
        Task NotifyChatMessageAsync(Guid chatId, ChatMessageDto message, IEnumerable<Guid> recipientUserIds, CancellationToken ct = default);
        Task NotifyChatInviteAsync(Guid invitedUserId, ChatInviteDto invite, CancellationToken ct = default);
        Task NotifyNotificationAsync(Guid userId, NotificationDto notif, CancellationToken ct = default);
        Task NotifyChatMessageDeletedAsync(Guid chatId, ChatMessageDeletedDto dto, CancellationToken ct = default);
        Task NotifyPresenceChangedAsync(Guid chatId, PresenceChangedDto dto, CancellationToken ct = default);
        Task NotifyChatTypingAsync(Guid chatId, ChatTypingDto dto, CancellationToken ct = default);
        Task NotifyChatReadReceiptAsync(Guid chatId, ChatReadReceiptDto dto, CancellationToken ct = default);
        Task NotifyChatMessageEditedAsync(Guid chatId, ChatMessageDto message, CancellationToken ct = default);
    }
}