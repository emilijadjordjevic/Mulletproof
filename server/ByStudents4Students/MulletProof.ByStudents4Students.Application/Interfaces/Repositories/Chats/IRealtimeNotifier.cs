using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IRealtimeNotifier
    {
        Task NotifyChatMessageAsync(Guid chatId, ChatMessageDto message, IEnumerable<Guid> recipientUserIds, CancellationToken ct = default);
        Task NotifyChatInviteAsync(Guid invitedUserId, ChatInviteDto invite, CancellationToken ct = default);
    }
}