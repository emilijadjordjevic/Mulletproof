namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record UpdateMeetingRequest(
        string Title,
        string StartsAt,
        string Location,
        string? Description,
        bool IsPublic,
        int ActivityTypeOptionId,
        int? MaxParticipants,
        bool IsOnline,
        string? OnlineMeetingUrl
    );
}
