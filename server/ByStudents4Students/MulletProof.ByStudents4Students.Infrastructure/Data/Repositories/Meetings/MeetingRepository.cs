using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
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
                    .ThenInclude(p => p.User)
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

        public async Task<List<MeetingListItemDto>> GetMyPastMeetingsAsync(
        Guid userId,
        DateTimeOffset nowUtc,
        CancellationToken ct = default)
            {
                return await _context.Meetings
                    .AsNoTracking()
                    .Where(m =>
                        m.StartsAt < nowUtc &&
                        (m.OrganizerId == userId || m.Participants.Any(p => p.UserId == userId))
                    )
                    .OrderByDescending(m => m.StartsAt)
                    .Select(m => new MeetingListItemDto(
                        m.Id,
                        m.Title,
                        m.StartsAt,
                        m.Location,
                        m.ImageUrl
                    ))
                    .ToListAsync(ct);
            }


        public async Task<List<Meeting>> GetPublicMeetingsAsync(CancellationToken ct)
        {
            return await _context.Meetings
                .AsNoTracking()
                .Where(m => m.IsPublic)
                .Include(m => m.Participants)
                .OrderBy(m => m.StartsAt)
                .ToListAsync(ct);
        }

        public async Task<int> CountForUserAsync(Guid userId, CancellationToken ct)
        {
            return await _context.Meetings
                .Where(m => m.Participants.Any(p => p.UserId == userId))
                .CountAsync(ct);
        }

        public async Task<List<MeetingParticipantDto1>> GetParticipantsAsync(Guid meetingId, Guid currentUserId, CancellationToken ct)
        {
            return await _context.MeetingParticipants
                .Where(p => p.MeetingId == meetingId && p.UserId != currentUserId)
                .Join(_context.Users,
                    participant => participant.UserId,
                    user => user.Id,
                    (participant, user) => new { participant, user })
                .GroupJoin(_context.MeetingUserReviews.Where(r => r.MeetingId == meetingId && r.ReviewerUserId == currentUserId),
                    combined => combined.user.Id,
                    review => review.ReviewedUserId,
                    (combined, reviews) => new MeetingParticipantDto1
                    {
                        Id = combined.user.Id.ToString(),
                        FullName = combined.user.FirstName + " " + combined.user.LastName,
                        ProfileImageUrl = combined.user.ProfileImageUrl,
                        RatingByCurrentUser = reviews.Select(r => (int?)r.Rating).FirstOrDefault()
                    })
                .ToListAsync(ct);
        }
        public Task DeleteAsync(Meeting meeting, CancellationToken ct)
        {
            _context.Meetings.Remove(meeting);
            return Task.CompletedTask;
        }

        public async Task<List<Meeting>> GetRecentMeetingsForUserAsync(Guid userId, int count, CancellationToken ct)
        {
            return await _context.Meetings
               .AsNoTracking()
               .Where(m => m.Participants.Any(p => p.UserId == userId))
               .OrderByDescending(m => m.StartsAt)
               .Take(count)
               .Include(m => m.Participants)
               .Include(m => m.ActivityOption)
               .ToListAsync(ct);
        }

        public async Task<List<Meeting>> GetMyMeetingsUpcomingAsync(Guid userId, DateTimeOffset now, CancellationToken ct)
        {
            return await _context.Meetings
                .Where(m => m.Participants.Any(p => p.UserId == userId))
                .Where(m => m.StartsAt > now)
                .OrderBy(m => m.StartsAt)
                .ToListAsync(ct);
        }

        public async Task<List<Meeting>> GetMyMeetingsPastAsync(Guid userId, DateTimeOffset now, CancellationToken ct)
        {
            return await _context.Meetings
                .Where(m => m.Participants.Any(p => p.UserId == userId))
                .Where(m => m.StartsAt <= now)
                .OrderByDescending(m => m.StartsAt)
                .ToListAsync(ct);
        }

        public async Task<Meeting?> GetByIdWithInvitesAsync(Guid meetingId, CancellationToken ct)
        {
            return await _context.Meetings
                .Include(m => m.Invites)
                .ThenInclude(i => i.InvitedUser)
                .FirstOrDefaultAsync(m => m.Id == meetingId, ct);
        }

        public async Task<List<Meeting>> GetUpcomingMeetingsInRangeAsync(DateTimeOffset startTime, DateTimeOffset endTime, CancellationToken ct)
        {
            return await _context.Meetings
                .AsNoTracking()
                .Where(m => m.StartsAt >= startTime && m.StartsAt <= endTime)
                .Include(m => m.Participants)
                .ToListAsync(ct);
        }

        public async Task<bool> HasMeetingAtTimeAsync(Guid userId, DateTimeOffset startsAt, DateTimeOffset endsAt, Guid? excludeMeetingId, CancellationToken ct)
        {
            var query = _context.Meetings
        .Where(m => m.Participants.Any(p => p.UserId == userId));

            if (excludeMeetingId.HasValue)
            {
                query = query.Where(m => m.Id != excludeMeetingId.Value);
            }

            return await query.AnyAsync(m =>
                m.StartsAt < endsAt &&
                m.StartsAt.AddHours(1) > startsAt,
                ct);
        }
    }
}