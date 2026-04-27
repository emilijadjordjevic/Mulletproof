using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingUserReviewRepository : IMeetingUserReviewRepository
    {
        private readonly ApplicationDbContext _context;

        public MeetingUserReviewRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public Task<MeetingUserReview?> GetAsync(Guid meetingId, Guid reviewerUserId, Guid reviewedUserId, CancellationToken ct)
        {
            return _context.MeetingUserReviews
                .FirstOrDefaultAsync(r =>
                    r.MeetingId == meetingId &&
                    r.ReviewerUserId == reviewerUserId &&
                    r.ReviewedUserId == reviewedUserId,
                    ct);
        }

        public Task AddAsync(MeetingUserReview review, CancellationToken ct)
        {
            return _context.MeetingUserReviews.AddAsync(review, ct).AsTask();
        }

        public Task DeleteAsync(MeetingUserReview review, CancellationToken ct)
        {
            _context.MeetingUserReviews.Remove(review);
            return Task.CompletedTask;
        }

        public Task<List<MeetingUserReview>> GetForUserAsync(Guid reviewedUserId, CancellationToken ct)
        {
            return _context.MeetingUserReviews
                .AsNoTracking()
                .Where(r => r.ReviewedUserId == reviewedUserId)
                .OrderByDescending(r => r.CreatedAt)
                .ToListAsync(ct);
        }

        public async Task<double?> GetAverageRatingAsync(Guid reviewedUserId, CancellationToken ct)
        {
            var query = _context.MeetingUserReviews
                .Where(r => r.ReviewedUserId == reviewedUserId);

            if (!await query.AnyAsync(ct))
                return null;

            return await query.AverageAsync(r => r.Rating, ct);
        }
    }
}
