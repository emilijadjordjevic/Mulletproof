using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings
{
    public interface IMeetingUserReviewRepository
    {
        Task<MeetingUserReview?> GetAsync(Guid meetingId, Guid reviewerUserId, Guid reviewedUserId, CancellationToken ct);
        Task AddAsync(MeetingUserReview review, CancellationToken ct);
        Task DeleteAsync(MeetingUserReview review, CancellationToken ct);
        Task<List<MeetingUserReview>> GetForUserAsync(Guid reviewedUserId, CancellationToken ct);
        Task<double?> GetAverageRatingAsync(Guid reviewedUserId, CancellationToken ct);
    }
}
