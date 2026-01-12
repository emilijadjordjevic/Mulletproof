namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record MeetingDetailsDto(
        Guid Id,
        string Title,
        DateTimeOffset StartsAt,
        string Location,
        string? Description,
        bool IsPublic,
        Guid OrganizerId,
        string OrganizerName,
        Guid ChatId,
        int ActivityTypeOptionId
    );
}