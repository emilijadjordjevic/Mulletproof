using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingRepository : IMeetingRepository
    {
        private readonly ApplicationDbContext _context;
        public MeetingRepository(ApplicationDbContext ctx)
        {
            this._context = ctx;
        }
        public Task AddAsync(Meeting meeting, CancellationToken ct)
        {
            return _context.Meetings.AddAsync(meeting, ct).AsTask();
        }

        public Task<Meeting?> GetByIdAsync(Guid id, CancellationToken ct)
        {
            return _context.Meetings
                    .Include(m => m.Organizer)
                    .Include(m => m.Participants)
                    .Include(m => m.Chat)
                    .FirstOrDefaultAsync(m => m.Id == id, ct);
        }

        //public async Task<List<MeetingListItemDto>> GetMyMeetingsAsync(Guid userId, CancellationToken ct)
        //{
        //    return await _context.MeetingParticipants
        //            .AsNoTracking()
        //            .Where(p => p.UserId == userId)
        //            .Select(p => p.Meeting)
        //            .OrderBy(m => m.StartsAt)
        //            .Select(m => new MeetingListItemDto(m.Id, m.Title, m.StartsAt, m.Location))
        //            .ToListAsync(ct);
        //}

        public Task<bool> IsParticipantAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            return _context.MeetingParticipants.AnyAsync(p => p.MeetingId == meetingId && p.UserId == userId, ct);
        }

        public Task SaveChangesAsync(CancellationToken ct)
        {
            return _context.SaveChangesAsync(ct);
        }

        public async Task<List<Meeting>> GetMyMeetingsAsync(Guid userId, CancellationToken ct)
        {
            return await _context.Meetings
                    .AsNoTracking()
                    .Where(m => m.Participants.Any(p => p.UserId == userId))
                    .Include(m => m.ActivityOption)
                    .Include(m => m.Chat)
                    .OrderBy(m => m.StartsAt)
                    .ToListAsync(ct);
        }
    }
}
