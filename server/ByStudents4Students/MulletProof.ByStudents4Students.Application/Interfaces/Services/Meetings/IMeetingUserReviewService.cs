using MulletProof.ByStudents4Students.Application.DTOs.Meetings;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings
{
    public interface IMeetingUserReviewService
    {
        Task CreateOrUpdateAsync(
            Guid meetingId,
            Guid reviewerUserId,
            Guid reviewedUserId,
            int rating,
            string? comment,
            CancellationToken ct);

        Task DeleteAsync(
            Guid meetingId,
            Guid reviewerUserId,
            Guid reviewedUserId,
            CancellationToken ct);

        Task<UserReviewsDto> GetUserReviewsAsync(
            Guid userId,
            CancellationToken ct);
    }
}
