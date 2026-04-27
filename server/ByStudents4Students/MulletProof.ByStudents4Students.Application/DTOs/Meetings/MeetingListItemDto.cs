namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record MeetingListItemDto(
        Guid Id,
        string Title,
        DateTimeOffset StartsAt,
        string Location,
        string? ImageUrl = null
    );
}
