using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Logging;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingParticipantRepository : IMeetingParticipantRepository
    {
        private readonly ApplicationDbContext _context;
        private readonly ILogger<MeetingParticipantRepository> _log;

        public MeetingParticipantRepository(ApplicationDbContext db, ILogger<MeetingParticipantRepository> log)
        {
            _context = db;
            _log = log;
        }

        public Task AddAsync(MeetingParticipant participant, CancellationToken ct)
        {
            return _context.MeetingParticipants.AddAsync(participant, ct).AsTask();
        }

        public Task<List<Guid>> GetActiveParticipantIdsAsync(Guid meetingId, CancellationToken ct)
        {
            return _context.MeetingParticipants
                       .Where(x => x.MeetingId == meetingId)
                       .Select(x => x.UserId)
                       .ToListAsync(ct);
        }

        public async Task<MeetingParticipant?> GetAsync(Guid meetingId, Guid userId, CancellationToken ct = default)
        {
            try
            {
                _log.LogInformation("DB GetAsync MeetingParticipant meetingId={MeetingId} userId={UserId} ctCancelled={Cancelled}",
                    meetingId, userId, ct.IsCancellationRequested);

                return await _context.MeetingParticipants
                    .FirstOrDefaultAsync(x => x.MeetingId == meetingId && x.UserId == userId, ct);
            }
            catch (OperationCanceledException oce) when (ct.IsCancellationRequested)
            {
                _log.LogWarning(oce, "DB GetAsync MeetingParticipant CANCELLED meetingId={MeetingId} userId={UserId}",
                    meetingId, userId);
                throw;
            }
            catch (Exception ex)
            {
                _log.LogError(ex, "DB GetAsync MeetingParticipant FAILED meetingId={MeetingId} userId={UserId}",
                    meetingId, userId);
                throw;
            }
        }

        public async Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct)
        {
            await _context.MeetingParticipants
                .Where(p => p.MeetingId == meetingId)
                .ExecuteDeleteAsync(ct);
        }

        public async Task DeleteAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            var mp = await _context.MeetingParticipants
                .FirstOrDefaultAsync(x => x.MeetingId == meetingId && x.UserId == userId, ct);

            if (mp == null) return;

            _context.MeetingParticipants.Remove(mp);
        }

        public async Task<List<Guid>> GetMeetingParticipantIdsAsync(Guid meetingId, CancellationToken ct)
        {
            return await _context.MeetingParticipants
                .Where(p => p.MeetingId == meetingId)
                .Select(p => p.UserId)
                .Distinct()
                .ToListAsync(ct);
        }

        public Task SaveChangesAsync(CancellationToken ct)
        {
            return _context.SaveChangesAsync(ct);
        }
    }
}
