using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings
{
    public interface IMeetingInvitationRepository
    {
        Task AddAsync(MeetingInvitation invite, CancellationToken ct);
        Task<MeetingInvitation?> GetByIdAsync(Guid inviteId, CancellationToken ct);
        Task<MeetingInvitation?> GetByMeetingAndUserAsync(Guid meetingId, Guid invitedUserId, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct);
        Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct);
        Task<List<MeetingInvitation>> GetPendingForMeetingAsync(Guid meetingId, CancellationToken ct);
    }
}