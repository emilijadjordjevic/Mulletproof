using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats
{
    public interface IChatService
    {
        Task<ChatDto> CreateDirectChatAsync(CreateDirectChatRequest req);
        Task<ChatDto> CreateGroupChatAsync(CreateGroupChatRequest req);

        Task<ChatInviteDto> InviteAsync(Guid chatId, InviteToChatRequest req);
        Task AcceptInviteAsync(Guid inviteId);
        Task DeclineInviteAsync(Guid inviteId);

        Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize);
        Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req);

        Task MarkChatReadAsync(MarkChatReadRequest req);
        Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct);
    }
}