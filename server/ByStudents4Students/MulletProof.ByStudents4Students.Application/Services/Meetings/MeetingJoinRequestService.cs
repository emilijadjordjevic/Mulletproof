using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingJoinRequestService : IMeetingJoinRequestService
    {
        private readonly IUserContext _user;
        private readonly IMeetingRepository _meetings;
        private readonly IMeetingJoinRequestRepository _requests;
        private readonly IMeetingParticipantRepository _participants;
        private readonly INotificationRepository _notifs;
        private readonly IRealtimeNotifier _realtime;

        public MeetingJoinRequestService(
            IUserContext user,
            IMeetingRepository meetings,
            IMeetingJoinRequestRepository requests,
            IMeetingParticipantRepository participants,
            INotificationRepository notifs,
            IRealtimeNotifier realtime)
        {
            _user = user;
            _meetings = meetings;
            _requests = requests;
            _participants = participants;
            _notifs = notifs;
            _realtime = realtime;
        }

        public async Task<Guid> RequestJoinAsync(Guid meetingId, string? message, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (!meeting.IsPublic) throw new InvalidOperationException("Not a public meeting.");
            if (meeting.StartsAt <= DateTimeOffset.UtcNow) throw new InvalidOperationException("Meeting already started/finished.");

            var p = await _participants.GetAsync(meetingId, _user.UserId, ct);
            if (p != null) throw new InvalidOperationException("Already joined.");

            var count = meeting.Participants.Count;
            if (meeting.MaxParticipants.HasValue && count >= meeting.MaxParticipants.Value)
                throw new InvalidOperationException("Meeting is full.");

            var pending = await _requests.GetPendingAsync(meetingId, _user.UserId, ct);
            if (pending != null) throw new InvalidOperationException("Request already pending.");

            var req = new MeetingJoinRequest
            {
                Id = Guid.NewGuid(),
                MeetingId = meetingId,
                RequesterUserId = _user.UserId,
                OrganizerUserId = meeting.OrganizerId,
                CreatedAt = DateTimeOffset.UtcNow,
                Message = message,
                Status = MeetingJoinRequestStatus.Pending
            };

            await _requests.AddAsync(req, ct);
            await _requests.SaveChangesAsync(ct);

            var requesterName = _user.FullName ?? "Korisnik";
            var notif = new UserNotification
            {
                Id = Guid.NewGuid(),
                UserId = meeting.OrganizerId,
                Type = NotificationType.MeetingJoinRequest,
                Title = "Zahtev za javni sastanak",
                Body = $"{requesterName} želi da se pridruži: {meeting.Title}",
                IsRead = false,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meetingId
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

            return req.Id;
        }

        public async Task ApproveAsync(Guid requestId, CancellationToken ct)
        {
            var req = await _requests.GetByIdAsync(requestId, ct) ?? throw new KeyNotFoundException("Request not found.");
            if (req.OrganizerUserId != _user.UserId) throw new UnauthorizedAccessException("Only organizer can approve.");
            if (req.Status != MeetingJoinRequestStatus.Pending) throw new InvalidOperationException("Not pending.");

            var meeting = await _meetings.GetByIdAsync(req.MeetingId, ct) ?? throw new KeyNotFoundException("Meeting not found.");

            var count = meeting.Participants.Count;
            if (meeting.MaxParticipants.HasValue && count >= meeting.MaxParticipants.Value)
                throw new InvalidOperationException("Meeting is full.");

            req.Status = MeetingJoinRequestStatus.Approved;
            req.RespondedAt = DateTimeOffset.UtcNow;

            await _participants.AddAsync(new MeetingParticipant
            {
                MeetingId = meeting.Id,
                UserId = req.RequesterUserId,
                IsOrganizer = false,
                JoinedAt = DateTimeOffset.UtcNow
            }, ct);

            await _requests.SaveChangesAsync(ct);
            await _participants.SaveChangesAsync(ct);

            var notif = new UserNotification
            {
                Id = Guid.NewGuid(),
                UserId = req.RequesterUserId,
                Type = NotificationType.MeetingJoinRequestApproved,
                Title = "Odobreno ✅",
                Body = $"Odobreno ti je prisustvo na: {meeting.Title}",
                IsRead = false,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meeting.Id,
                ChatId = meeting.Chat?.Id
            };

            await _notifs.AddAsync(notif, ct);
            await _notifs.SaveChangesAsync(ct);

            await _realtime.NotifyNotificationAsync(
                req.RequesterUserId,
                new NotificationDto(
                    notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                    notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId
                ),
                ct
            );
        }

        public async Task DeclineAsync(Guid requestId, CancellationToken ct)
        {
            var req = await _requests.GetByIdAsync(requestId, ct) ?? throw new KeyNotFoundException("Request not found.");
            if (req.OrganizerUserId != _user.UserId) throw new UnauthorizedAccessException("Only organizer can decline.");
            if (req.Status != MeetingJoinRequestStatus.Pending) throw new InvalidOperationException("Not pending.");

            req.Status = MeetingJoinRequestStatus.Declined;
            req.RespondedAt = DateTimeOffset.UtcNow;

            await _requests.SaveChangesAsync(ct);

            var meeting = await _meetings.GetByIdAsync(req.MeetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            var notif = new UserNotification
            {
                Id = Guid.NewGuid(),
                UserId = req.RequesterUserId,
                Type = NotificationType.MeetingJoinRequestDeclined,
                Title = "Odbijeno",
                Body = $"Odbijen ti je zahtev za: {meeting.Title}",
                IsRead = false,
                CreatedAt = DateTimeOffset.UtcNow,
                MeetingId = meeting.Id
            };

            await _notifs.AddAsync(notif, ct);
            await _notifs.SaveChangesAsync(ct);

            await _realtime.NotifyNotificationAsync(
                req.RequesterUserId,
                new NotificationDto(notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                    notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId),  ct);
        }

        public async Task<List<(Guid RequestId, Guid RequesterUserId, string? Message, DateTimeOffset CreatedAt)>> GetPendingAsync(Guid meetingId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct) ?? throw new KeyNotFoundException("Meeting not found.");
            if (meeting.OrganizerId != _user.UserId) throw new UnauthorizedAccessException("Only organizer.");

            var list = await _requests.GetPendingForMeetingAsync(meetingId, ct);
            return list.Select(x => (x.Id, x.RequesterUserId, x.Message, x.CreatedAt)).ToList();
        }
    }
}
