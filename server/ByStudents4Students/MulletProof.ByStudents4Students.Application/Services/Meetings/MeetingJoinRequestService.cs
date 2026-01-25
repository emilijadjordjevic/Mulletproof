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
using Microsoft.Extensions.Logging;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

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
        private readonly IChatMemberRepository _chatMembers;
        private readonly ILogger<MeetingJoinRequestService> _log;


        public MeetingJoinRequestService(
            IUserContext user,
            IMeetingRepository meetings,
            IMeetingJoinRequestRepository requests,
            IMeetingParticipantRepository participants,
            INotificationRepository notifs,
            IRealtimeNotifier realtime,
            IChatMemberRepository chatMembers,
            ILogger<MeetingJoinRequestService> log)
        {
            _user = user;
            _meetings = meetings;
            _requests = requests;
            _participants = participants;
            _notifs = notifs;
            _realtime = realtime;
            _log = log;
            _chatMembers = chatMembers;
        }

        public async Task<Guid> RequestJoinAsync(Guid meetingId, string? message, CancellationToken ct)
        {
            _log.LogInformation("RequestJoinAsync start meetingId={MeetingId} ctCancelled={Cancelled}",
                meetingId, ct.IsCancellationRequested);

            try
            {
                _log.LogInformation("Step 1: Load meeting {MeetingId}", meetingId);
                var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                    ?? throw new KeyNotFoundException("Meeting not found.");

                _log.LogInformation("Step 2: Validate meeting public={Public} startsAt={StartsAt} now={Now} organizer={Org}",
                    meeting.IsPublic, meeting.StartsAt, DateTimeOffset.UtcNow, meeting.OrganizerId);

                if (!meeting.IsPublic) throw new InvalidOperationException("Not a public meeting.");
                if (meeting.StartsAt <= DateTimeOffset.UtcNow) throw new InvalidOperationException("Meeting already started/finished.");

                _log.LogInformation("Step 3: Read userId from context");
                var userId = _user.UserId;
                _log.LogInformation("UserId={UserId}", userId);

                _log.LogInformation("Step 4: Check participant exists meetingId={MeetingId} userId={UserId}", meetingId, userId);
                var p = await _participants.GetAsync(meetingId, userId, CancellationToken.None);
                _log.LogInformation("Participant exists? {Exists}", p != null);
                if (p != null) throw new InvalidOperationException("Already joined.");

                _log.LogInformation("Step 5: Count/capacity count={Count} max={Max}",
                    meeting.Participants.Count, meeting.MaxParticipants);

                var count = meeting.Participants.Count;
                if (meeting.MaxParticipants.HasValue && count >= meeting.MaxParticipants.Value)
                    throw new InvalidOperationException("Meeting is full.");

                _log.LogInformation("Step 6: Check pending join request meetingId={MeetingId} userId={UserId}", meetingId, userId);
                var pending = await _requests.GetPendingAsync(meetingId, userId, CancellationToken.None);
                _log.LogInformation("Pending exists? {Exists}", pending != null);
                if (pending != null) throw new InvalidOperationException("Request already pending.");

                _log.LogInformation("Step 7: Create join request row");
                var req = new MeetingJoinRequest
                {
                    Id = Guid.NewGuid(),
                    MeetingId = meetingId,
                    RequesterUserId = userId,
                    OrganizerUserId = meeting.OrganizerId,
                    CreatedAt = DateTimeOffset.UtcNow,
                    Message = message,
                    Status = MeetingJoinRequestStatus.Pending
                };

                _log.LogInformation("Step 8: Save join request reqId={ReqId}", req.Id);
                await _requests.AddAsync(req, ct);
                await _requests.SaveChangesAsync(ct);

                _log.LogInformation("Step 9: Create organizer notification");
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
                    MeetingId = meetingId,
                    MeetingJoinRequestId = req.Id
                };

                _log.LogInformation("Step 10: Save notification notifId={NotifId} organizerId={OrganizerId}",
                    notif.Id, meeting.OrganizerId);

                await _notifs.AddAsync(notif, ct);
                await _notifs.SaveChangesAsync(ct);

                _log.LogInformation("Step 11: Realtime notify organizerId={OrganizerId} notifId={NotifId} joinReqId={JoinReqId}",
                    meeting.OrganizerId, notif.Id, notif.MeetingJoinRequestId);

                await _realtime.NotifyNotificationAsync(
                    meeting.OrganizerId,
                    new NotificationDto(
                        notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                        notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId,
                        notif.MeetingJoinRequestId
                    ),
                    ct
                );

                _log.LogInformation("RequestJoinAsync success reqId={ReqId}", req.Id);
                return req.Id;
            }
            catch (OperationCanceledException oce) when (ct.IsCancellationRequested)
            {
                _log.LogWarning(oce, "RequestJoinAsync CANCELLED meetingId={MeetingId}", meetingId);
                throw;
            }
            catch (Exception ex)
            {
                _log.LogError(ex, "RequestJoinAsync FAILED meetingId={MeetingId}", meetingId);
                throw;
            }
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

            if (meeting.Chat != null)
            {
                var existing = await _chatMembers.GetAsync(meeting.Chat.Id, req.RequesterUserId, ct);
                if (existing == null)
                {
                    await _chatMembers.AddAsync(new MulletProof.ByStudents4Students.Domain.Entities.Chats.ChatMember
                    {
                        ChatId = meeting.Chat.Id,
                        UserId = req.RequesterUserId,
                        Role = MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum.ChatMemberRole.Member,
                        JoinedAt = DateTimeOffset.UtcNow,
                        LeftAt = null,
                        LastReadAt = DateTimeOffset.UtcNow
                    }, ct);

                    await _chatMembers.SaveChangesAsync(ct);
                }
            }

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
                    notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId,
                    notif.MeetingJoinRequestId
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
            new NotificationDto(
                notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId,
                notif.MeetingJoinRequestId
            ),
            ct
        );
        }

        //public async Task<List<(Guid RequestId, Guid RequesterUserId, string? Message, DateTimeOffset CreatedAt)>> GetPendingAsync(Guid meetingId, CancellationToken ct)
        //{
        //var meeting = await _meetings.GetByIdAsync(meetingId, ct) ?? throw new KeyNotFoundException("Meeting not found.");
        //    if (meeting.OrganizerId != _user.UserId) throw new UnauthorizedAccessException("Only organizer.");

        //var list = await _requests.GetPendingForMeetingAsync(meetingId, ct);
        //    return list.Select(x => (x.Id, x.RequesterUserId, x.Message, x.CreatedAt)).ToList();
        //}

        public async Task<List<PendingJoinRequestDto>> GetPendingAsync(Guid meetingId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct) ?? throw new KeyNotFoundException("Meeting not found.");
            if (meeting.OrganizerId != _user.UserId) throw new UnauthorizedAccessException("Only organizer.");

            var list = await _requests.GetPendingForMeetingAsync(meetingId, ct);
            return list.Select(x => new PendingJoinRequestDto(
                x.Id,
                x.RequesterUserId,
                x.Message,
                x.CreatedAt
            )).ToList();
        }
    }
}