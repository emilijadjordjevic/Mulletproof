using MulletProof.ByStudents4Students.Application.DTOs.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings
{
    public interface IMeetingInviteService
    {
        Task<MeetingInviteDto> InviteAsync(Guid meetingId, InviteToMeetingRequest req, CancellationToken ct);
        Task AcceptAsync(Guid inviteId, CancellationToken ct);
        Task DeclineAsync(Guid inviteId, CancellationToken ct);
    }
}