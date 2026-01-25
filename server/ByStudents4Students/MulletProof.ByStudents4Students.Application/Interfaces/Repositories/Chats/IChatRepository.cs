using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats
{
    public interface IChatRepository
    {
        Task<Chat?> GetByIdAsync(Guid chatId, CancellationToken ct = default);
        Task<Chat?> FindDirectChatAsync(Guid userA, Guid userB, CancellationToken ct = default);
        Task<Chat?> GetByMeetingIdAsync(Guid meetingId, CancellationToken ct = default);
        Task AddAsync(Chat chat, CancellationToken ct = default);
        Task DeleteByMeetingIdAsync(Guid meetingId, CancellationToken ct);
        Task<List<ChatMessage>> GetMessagesAsync(Guid meetingId, CancellationToken ct);
        Task<ChatMessage?> GetMessageAsync(Guid meetingId, Guid messageId, CancellationToken ct);
        Task<List<ChatMemberInfoDto>> GetChatMembersAsync(Guid meetingId, Guid chatId, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct = default);
    }
}