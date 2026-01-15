using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingUserReviewService : IMeetingUserReviewService
    {
        private readonly IMeetingUserReviewRepository _reviews;
        private readonly IMeetingRepository _meetings;

        public MeetingUserReviewService(IMeetingUserReviewRepository reviews, IMeetingRepository meetings)
        {
            _reviews = reviews;
            _meetings = meetings;
        }

        public async Task CreateOrUpdateAsync(Guid meetingId, Guid reviewerUserId, Guid reviewedUserId, int rating, string? comment, CancellationToken ct)
        {
            if (reviewerUserId == reviewedUserId)
                throw new ArgumentException("Cannot review yourself.");

            if (rating < 1 || rating > 5)
                throw new ArgumentException("Rating must be between 1 and 5.");

            var isParticipant = await _meetings.IsParticipantAsync(meetingId, reviewerUserId, ct)
                               && await _meetings.IsParticipantAsync(meetingId, reviewedUserId, ct);

            if (!isParticipant)
                throw new UnauthorizedAccessException("Both users must attend the meeting.");

            var existing = await _reviews.GetAsync(
                meetingId,
                reviewerUserId,
                reviewedUserId,
                ct);

            if (existing == null)
            {
                var review = new MeetingUserReview
                {
                    MeetingId = meetingId,
                    ReviewerUserId = reviewerUserId,
                    ReviewedUserId = reviewedUserId,
                    Rating = rating,
                    Comment = comment
                };

                await _reviews.AddAsync(review, ct);
            }
            else
            {
                existing.Rating = rating;
                existing.Comment = comment;
                existing.UpdatedAt = DateTime.UtcNow;
            }

            await _meetings.SaveChangesAsync(ct);
        }

        public async Task DeleteAsync(Guid meetingId, Guid reviewerUserId, Guid reviewedUserId, CancellationToken ct)
        {
            var review = await _reviews.GetAsync(
                meetingId,
                reviewerUserId,
                reviewedUserId,
                ct);

            if (review == null)
                throw new KeyNotFoundException("Review not found.");

            if (review.ReviewerUserId != reviewerUserId)
                throw new UnauthorizedAccessException();

            await _reviews.DeleteAsync(review, ct);
            await _meetings.SaveChangesAsync(ct);
        }

        public async Task<UserReviewsDto> GetUserReviewsAsync(Guid userId, CancellationToken ct)
        {
            var reviews = await _reviews.GetForUserAsync(userId, ct);
            var avg = await _reviews.GetAverageRatingAsync(userId, ct);

            var items = reviews.Select(r => new UserReviewItemDto(
                r.MeetingId,
                r.ReviewerUserId,
                r.Rating,
                r.Comment,
                r.CreatedAt
            )).ToList();

            return new UserReviewsDto(avg, items);
        }
    }
}
