using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingParticipantRepository : IMeetingParticipantRepository
    {
        private readonly ApplicationDbContext _context;
        public MeetingParticipantRepository(ApplicationDbContext db)
        {
            _context = db;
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

        public Task<MeetingParticipant?> GetAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            return _context.MeetingParticipants.FirstOrDefaultAsync(x => x.MeetingId == meetingId && x.UserId == userId, ct);
        }

        public Task SaveChangesAsync(CancellationToken ct)
        {
            return _context.SaveChangesAsync(ct);
        }
    }
}
