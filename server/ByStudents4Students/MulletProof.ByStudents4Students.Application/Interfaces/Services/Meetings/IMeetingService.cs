using MulletProof.ByStudents4Students.Application.DTOs.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings
{
    public interface IMeetingService
    {
        Task<List<MeetingListItemDto>> GetMyMeetingsAsync(Guid userId, CancellationToken ct);
        Task<MeetingDetailsDto> GetDetailsAsync(Guid meetingId, Guid userId, CancellationToken ct);
        Task<Guid> CreateAsync(Guid userId, CreateMeetingRequest req, CancellationToken ct);
    }
}
