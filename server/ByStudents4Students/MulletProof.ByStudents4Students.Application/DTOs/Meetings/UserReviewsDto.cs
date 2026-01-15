namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record UserReviewsDto(
        double? AverageRating,
        IReadOnlyList<UserReviewItemDto> Reviews
    );
}
