namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record CreateOrUpdateUserReviewRequest(
            Guid ReviewedUserId,
            int Rating,
            string? Comment
        );
}
