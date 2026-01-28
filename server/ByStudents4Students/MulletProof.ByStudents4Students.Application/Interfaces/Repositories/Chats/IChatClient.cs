using MulletProof.ByStudents4Students.Application.DTOs.Chats;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.DTOs.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatClient
    {
        Task ChatMessageReceived(ChatMessageDto message);
        Task ChatInviteReceived(ChatInviteDto invite);
        Task ChatMessageEdited(ChatMessageDto message);
        Task NotificationReceived(NotificationDto notification);
        Task ChatMessageDeleted(ChatMessageDeletedDto dto);
        Task PresenceChanged(PresenceChangedDto dto);
        Task ChatTyping(ChatTypingDto dto);
        Task ChatReadReceipt(ChatReadReceiptDto dto);
    }
}