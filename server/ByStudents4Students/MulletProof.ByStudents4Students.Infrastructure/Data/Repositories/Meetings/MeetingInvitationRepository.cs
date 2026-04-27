using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using System;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings
{
    public class MeetingInvitationRepository : IMeetingInvitationRepository
    {
        private readonly ApplicationDbContext _context;
        public MeetingInvitationRepository(ApplicationDbContext db)
        {
            _context = db;
        }
        public Task AddAsync(MeetingInvitation invite, CancellationToken ct)
        {
             return _context.MeetingInvitations.AddAsync(invite).AsTask();
        }

        public Task<MeetingInvitation?> GetByIdAsync(Guid inviteId, CancellationToken ct)
        {
            return _context.MeetingInvitations.FirstOrDefaultAsync(x => x.Id == inviteId, ct);
        }

        public Task<MeetingInvitation?> GetByMeetingAndUserAsync(Guid meetingId, Guid invitedUserId, CancellationToken ct)
        {
            return _context.MeetingInvitations.FirstOrDefaultAsync(x => x.MeetingId == meetingId && x.InvitedUserId == invitedUserId, ct);
        }

        public Task SaveChangesAsync(CancellationToken ct)
        {
            return _context.SaveChangesAsync(ct);
        }

        public async Task DeleteForMeetingAsync(Guid meetingId, CancellationToken ct)
        {
            var invites = await _context.MeetingInvitations
                .Where(i => i.MeetingId == meetingId)
                .ToListAsync(ct);

            _context.MeetingInvitations.RemoveRange(invites);
        }

        public Task<List<MeetingInvitation>> GetPendingForMeetingAsync(Guid meetingId, CancellationToken ct)
        {
            return _context.MeetingInvitations
                .AsNoTracking()
                .Include(i => i.InvitedUser)
                .Where(i => i.MeetingId == meetingId && i.Status == MeetingInviteStatus.Pending)
                .OrderByDescending(i => i.CreatedAt)
                .ToListAsync(ct);
        }
    }
}
