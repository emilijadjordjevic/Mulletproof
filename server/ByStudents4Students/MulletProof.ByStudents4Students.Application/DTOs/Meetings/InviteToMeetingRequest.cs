namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record InviteToMeetingRequest(
        Guid InvitedUserId,
        string? Message
    );
}
