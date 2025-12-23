using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatClient
    {
        Task ChatMessageReceived(ChatMessageDto message);
        Task ChatInviteReceived(ChatInviteDto invite);
    }
}