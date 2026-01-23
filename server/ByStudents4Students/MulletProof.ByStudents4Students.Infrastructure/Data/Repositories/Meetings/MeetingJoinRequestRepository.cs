using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Logging;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingJoinRequestRepository : IMeetingJoinRequestRepository
    {
        private readonly ApplicationDbContext _ctx;
        private readonly ILogger<MeetingJoinRequestRepository> _log;

        public MeetingJoinRequestRepository(ApplicationDbContext ctx, ILogger<MeetingJoinRequestRepository> log)
        {
            _ctx = ctx;
            _log = log;
        }

        public Task<MeetingJoinRequest?> GetByIdAsync(Guid id, CancellationToken ct)
            => _ctx.MeetingJoinRequests.FirstOrDefaultAsync(x => x.Id == id, ct);

        public async Task<MeetingJoinRequest?> GetPendingAsync(Guid meetingId, Guid requesterUserId, CancellationToken ct)
        {
            try
            {
                _log.LogInformation("DB GetPendingAsync meetingId={MeetingId} requesterUserId={UserId} ctCancelled={Cancelled}",
                    meetingId, requesterUserId, ct.IsCancellationRequested);

                return await _ctx.MeetingJoinRequests.FirstOrDefaultAsync(x =>
                    x.MeetingId == meetingId &&
                    x.RequesterUserId == requesterUserId &&
                    x.Status == MeetingJoinRequestStatus.Pending, ct);
            }
            catch (OperationCanceledException oce) when (ct.IsCancellationRequested)
            {
                _log.LogWarning(oce, "DB GetPendingAsync CANCELLED meetingId={MeetingId} requesterUserId={UserId}",
                    meetingId, requesterUserId);
                throw;
            }
            catch (Exception ex)
            {
                _log.LogError(ex, "DB GetPendingAsync FAILED meetingId={MeetingId} requesterUserId={UserId}",
                    meetingId, requesterUserId);
                throw;
            }
        }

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
