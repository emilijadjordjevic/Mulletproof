using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingJoinRequestRepository : IMeetingJoinRequestRepository
    {
        private readonly ApplicationDbContext _ctx;
        public MeetingJoinRequestRepository(ApplicationDbContext ctx) => _ctx = ctx;

        public Task<MeetingJoinRequest?> GetByIdAsync(Guid id, CancellationToken ct)
            => _ctx.MeetingJoinRequests.FirstOrDefaultAsync(x => x.Id == id, ct);

        public Task<MeetingJoinRequest?> GetPendingAsync(Guid meetingId, Guid requesterUserId, CancellationToken ct)
            => _ctx.MeetingJoinRequests.FirstOrDefaultAsync(x =>
                x.MeetingId == meetingId &&
                x.RequesterUserId == requesterUserId &&
                x.Status == MeetingJoinRequestStatus.Pending, ct);

        public Task<List<MeetingJoinRequest>> GetPendingForMeetingAsync(Guid meetingId, CancellationToken ct)
            => _ctx.MeetingJoinRequests
                .AsNoTracking()
                .Where(x => x.MeetingId == meetingId && x.Status == MeetingJoinRequestStatus.Pending)
                .OrderByDescending(x => x.CreatedAt)
                .ToListAsync(ct);

        public Task AddAsync(MeetingJoinRequest req, CancellationToken ct)
            => _ctx.MeetingJoinRequests.AddAsync(req, ct).AsTask();

        public Task SaveChangesAsync(CancellationToken ct)
            => _ctx.SaveChangesAsync(ct);
    }
}
