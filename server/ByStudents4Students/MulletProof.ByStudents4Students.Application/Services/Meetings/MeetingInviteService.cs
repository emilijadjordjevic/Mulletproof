using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingInviteService : IMeetingInviteService
    {
        private readonly IUserContext _user;
        private readonly IMeetingRepository _meetings;
        private readonly IMeetingInvitationRepository _invites;
        private readonly IMeetingParticipantRepository _participants;

        public MeetingInviteService(IUserContext user, IMeetingRepository meetings, IMeetingInvitationRepository invites, IMeetingParticipantRepository participants)
        {
            _user = user;
            _meetings = meetings;
            _invites = invites;
            _participants = participants;
        }
        public async Task<MeetingInviteDto> InviteAsync(Guid meetingId, InviteToMeetingRequest req, CancellationToken ct)
        {
            if (req.InvitedUserId == Guid.Empty) throw new ArgumentException("InvitedUserId required.");

            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != _user.UserId)
                throw new UnauthorizedAccessException("Only organizer can invite.");

            var alreadyParticipant = await _participants.GetAsync(meetingId, req.InvitedUserId, ct);
            //if (alreadyParticipant != null && alreadyParticipant.LeftAt == null)
            //    throw new InvalidOperationException("User already participates.");

            var existing = await _invites.GetByMeetingAndUserAsync(meetingId, req.InvitedUserId, ct);
            if (existing != null && existing.Status == MeetingInviteStatus.Pending)
                throw new InvalidOperationException("Invite already pending.");

            var invite = existing ?? new MeetingInvitation
            {
                Id = Guid.NewGuid(),
                MeetingId = meetingId,
                InvitedUserId = req.InvitedUserId,
                InvitedByUserId = _user.UserId,
                CreatedAt = DateTimeOffset.UtcNow
            };

            invite.InvitedByUserId = _user.UserId;
            invite.Message = req.Message;
            invite.Status = MeetingInviteStatus.Pending;
            invite.RespondedAt = null;

            if (existing == null)
                await _invites.AddAsync(invite, ct);

            await _invites.SaveChangesAsync(ct);

            return new MeetingInviteDto
            (
                invite.Id,
                invite.MeetingId,
                invite.InvitedUserId,
                invite.InvitedByUserId,
                (int)invite.Status,
                invite.CreatedAt,
                invite.RespondedAt,
                invite.Message
            );
        }

        public async Task AcceptAsync(Guid inviteId, CancellationToken ct)
        {
            var invite = await _invites.GetByIdAsync(inviteId, ct)
                ?? throw new InvalidOperationException("Invite not found.");

            if (invite.InvitedUserId != _user.UserId)
                throw new UnauthorizedAccessException("Not your invite.");

            if (invite.Status != MeetingInviteStatus.Pending)
                throw new InvalidOperationException("Invite not pending.");

            invite.Status = MeetingInviteStatus.Accepted;
            invite.RespondedAt = DateTimeOffset.UtcNow;

            var p = await _participants.GetAsync(invite.MeetingId, _user.UserId, ct);
            if (p == null)
            {
                await _participants.AddAsync(new MeetingParticipant
                {
                    MeetingId = invite.MeetingId,
                    UserId = _user.UserId,
                    IsOrganizer = false,
                    JoinedAt = DateTimeOffset.UtcNow
                }, ct);
            }
            else
            {
                //p.LeftAt = null;
                p.JoinedAt = DateTimeOffset.UtcNow;
            }

            await _invites.SaveChangesAsync(ct);
            await _participants.SaveChangesAsync(ct);
        }

        public async Task DeclineAsync(Guid inviteId, CancellationToken ct)
        {
            var invite = await _invites.GetByIdAsync(inviteId, ct)
                ?? throw new InvalidOperationException("Invite not found.");

            if (invite.InvitedUserId != _user.UserId)
                throw new UnauthorizedAccessException("Not your invite.");

            if (invite.Status != MeetingInviteStatus.Pending)
                throw new InvalidOperationException("Invite not pending.");

            invite.Status = MeetingInviteStatus.Declined;
            invite.RespondedAt = DateTimeOffset.UtcNow;

            await _invites.SaveChangesAsync(ct);
        }
    }
}