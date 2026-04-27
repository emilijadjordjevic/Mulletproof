using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats
{
    public interface IChatService
    {
        Task<Guid> CreateMeetingChatAsync(Guid meetingId, string? title, CancellationToken ct = default);

        Task<List<ChatMessageDto>> GetMessagesAsync(Guid chatId, int page, int batchSize, CancellationToken ct = default);
        Task<ChatMessageDto> SendMessageAsync(SendMessageRequest req, CancellationToken ct = default);
        Task MarkChatReadAsync(MarkChatReadRequest req, CancellationToken ct = default);

        Task<List<ChatMemberInfoDto>> GetMembersAsync(Guid chatId, Guid requesterUserId, CancellationToken ct = default);

        Task DeleteMessageAsync(Guid chatId, Guid messageId, Guid requesterUserId, CancellationToken ct = default);
        Task<ChatMessageDto> EditMessageAsync(Guid chatId, Guid messageId, Guid requesterUserId, string newContent, CancellationToken ct = default);
    }
}