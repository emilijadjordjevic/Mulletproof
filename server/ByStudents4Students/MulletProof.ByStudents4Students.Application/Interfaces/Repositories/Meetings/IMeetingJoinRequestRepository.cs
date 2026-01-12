using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings
{
    public interface IMeetingJoinRequestRepository
    {
        Task<MeetingJoinRequest?> GetByIdAsync(Guid id, CancellationToken ct);
        Task<MeetingJoinRequest?> GetPendingAsync(Guid meetingId, Guid requesterUserId, CancellationToken ct);
        Task<List<MeetingJoinRequest>> GetPendingForMeetingAsync(Guid meetingId, CancellationToken ct);

        Task AddAsync(MeetingJoinRequest req, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct);
    }
}
