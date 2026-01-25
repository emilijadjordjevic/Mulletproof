using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingInviteService : IMeetingInviteService
    {
        private readonly IUserContext _user;
        private readonly IMeetingRepository _meetings;
        private readonly IMeetingInvitationRepository _invites;
        private readonly IMeetingParticipantRepository _participants;
        private readonly INotificationRepository _notifs;
        private readonly IRealtimeNotifier _realtime;
        private readonly IChatMemberRepository _chatMembers;
        private readonly IChatRepository _chats;

        public MeetingInviteService(IUserContext user, IMeetingRepository meetings, IMeetingInvitationRepository invites, IMeetingParticipantRepository participants, INotificationRepository notifs, IRealtimeNotifier realtime, IChatMemberRepository chatMembers, IChatRepository chats)
        {
            _user = user;
            _meetings = meetings;
            _invites = invites;
            _participants = participants;
            _notifs = notifs;
            _realtime = realtime;
            _chatMembers = chatMembers;
            _chats = chats;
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

            var inviterName = _user.FullName ?? "Korisnik";
            var notif = new UserNotification
            {
                Id = Guid.NewGuid(),
                UserId = req.InvitedUserId,
                Type = NotificationType.MeetingInvite,
                Title = "Zahtev za sastanak",
                Body = $"{inviterName} te poziva na sastanak: {meeting.Title}",
                IsRead = false,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meetingId,
                MeetingInviteId = invite.Id
            };

            await _notifs.AddAsync(notif, ct);
            await _notifs.SaveChangesAsync(ct);

            await _realtime.NotifyNotificationAsync(
                req.InvitedUserId,
                new NotificationDto(
                    notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                    notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId
                ),
                ct
            );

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

            var meeting = await _meetings.GetByIdAsync(invite.MeetingId, ct)
        ?? throw new KeyNotFoundException("Meeting not found.");

            await _invites.SaveChangesAsync(ct);
            await _participants.SaveChangesAsync(ct);

            if (meeting.OrganizerId != _user.UserId)
            {
                var name = _user.FullName ?? "Korisnik";

                var notif = new UserNotification
                {
                    Id = Guid.NewGuid(),
                    UserId = meeting.OrganizerId,
                    Type = NotificationType.MeetingInviteAccepted,
                    Title = "Poziv prihvaćen",
                    Body = $"{name} je prihvatio/la poziv za sastanak: {meeting.Title}",
                    IsRead = false,
                    CreatedAt = DateTimeOffset.UtcNow,
                    MeetingId = invite.MeetingId,
                    MeetingInviteId = null
                };

                await _notifs.AddAsync(notif, ct);
                await _notifs.SaveChangesAsync(ct);

                await _realtime.NotifyNotificationAsync(
                    meeting.OrganizerId,
                    new NotificationDto(
                        notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                        notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId
                    ),
                    ct
                );

                var chat = await _chats.GetByMeetingIdAsync(invite.MeetingId, ct);
                if (chat != null)
                {
                    var existing = await _chatMembers.GetAsync(chat.Id, _user.UserId, ct);
                    if (existing == null)
                    {
                        await _chatMembers.AddAsync(new ChatMember
                        {
                            ChatId = chat.Id,
                            UserId = _user.UserId,
                            Role = ChatMemberRole.Member,
                            JoinedAt = DateTimeOffset.UtcNow,
                            LeftAt = null,
                            LastReadAt = DateTimeOffset.UtcNow
                        }, ct);

                        await _chatMembers.SaveChangesAsync(ct);
                    }
                    else
                    {
                        existing.LeftAt = null;
                        existing.JoinedAt = DateTimeOffset.UtcNow;
                        existing.LastReadAt = DateTimeOffset.UtcNow;

                        await _chatMembers.SaveChangesAsync(ct); // no Update()
                    }
                }
            }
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

            var meeting = await _meetings.GetByIdAsync(invite.MeetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            var name = _user.FullName ?? "Korisnik";
            var notif = new UserNotification
            {
                Id = Guid.NewGuid(),
                UserId = meeting.OrganizerId,
                Type = NotificationType.MeetingInviteDeclined,
                Title = "Poziv odbijen",
                Body = $"{name} je odbio/la poziv za sastanak: {meeting.Title}",
                IsRead = false,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meeting.Id
            };

            await _notifs.AddAsync(notif, ct);
            await _notifs.SaveChangesAsync(ct);

            await _realtime.NotifyNotificationAsync(
                meeting.OrganizerId,
                new NotificationDto(notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                    notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId), ct);
        }
    }
}