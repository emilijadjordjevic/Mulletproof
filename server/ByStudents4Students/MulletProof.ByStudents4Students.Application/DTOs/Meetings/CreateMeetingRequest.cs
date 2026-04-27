namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record CreateMeetingRequest(
        string Title,
        DateTimeOffset StartsAt,
        string Location,
        string? Description,
        bool IsPublic,
        int ActivityTypeOptionId,
        List<Guid>? InvitedUserIds,
        int? MaxParticipants,
        bool IsOnline,
        string? OnlineMeetingUrl,
        int DurationMinutes = 60
    );
}