using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings
{
    public interface IMeetingParticipantRepository
    {
        Task<MeetingParticipant?> GetAsync(Guid meetingId, Guid userId, CancellationToken ct);
        Task AddAsync(MeetingParticipant participant, CancellationToken ct);
        Task<List<Guid>> GetActiveParticipantIdsAsync(Guid meetingId, CancellationToken ct);
        Task<List<Guid>> GetMeetingParticipantIdsAsync(Guid meetingId, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct);
        Task DeleteAsync(Guid meetingId, Guid userId, CancellationToken ct);
        Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct);
    }
}