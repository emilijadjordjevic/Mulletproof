namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record UpdateMeetingRequest(
        string Title,
        DateTimeOffset StartsAt,
        string Location,
        string? Description,
        bool IsPublic,
        int ActivityTypeOptionId
    );
}
