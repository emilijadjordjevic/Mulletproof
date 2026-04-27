namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record UserReviewItemDto(
        Guid MeetingId,
        Guid ReviewerUserId,
        int Rating,
        string? Comment,
        DateTime CreatedAt
    );
}
