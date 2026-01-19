using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _meetings;
        private readonly IChatRepository _chats;
        private readonly IMeetingInvitationRepository _invites;
        private readonly INotificationRepository _notifs;
        private readonly IRealtimeNotifier _realtime;

        public MeetingService(IMeetingRepository meetings, IChatRepository chatService, IMeetingInvitationRepository invites, INotificationRepository notifs, IRealtimeNotifier realtime)
        {
            _meetings = meetings;
            _chats = chatService;
            _invites = invites;
            _notifs = notifs;
            _realtime = realtime;
        }
        public async Task<Guid> CreateAsync(Guid userId, CreateMeetingRequest req, CancellationToken ct)
        {
            if (string.IsNullOrWhiteSpace(req.Title))
                throw new ArgumentException("Title required.");

            if (string.IsNullOrWhiteSpace(req.Location))
                throw new ArgumentException("Location required.");

            var meeting = new Meeting
            {
                Id = Guid.NewGuid(),
                OrganizerId = userId,
                Title = req.Title.Trim(),
                StartsAt = req.StartsAt.ToUniversalTime(),
                Location = req.Location.Trim(),
                Description = req.Description,
                IsPublic = req.IsPublic,
                ActivityTypeOptionId = req.ActivityTypeOptionId
            };

            meeting.Participants.Add(new MeetingParticipant
            {
                MeetingId = meeting.Id,
                UserId = userId,
                IsOrganizer = true,
                JoinedAt = DateTimeOffset.UtcNow
            });

            var meetingId = meeting.Id;

            var chat = new Chat
            {
                Id = Guid.NewGuid(),
                MeetingId = meetingId,
                Title = meeting.Title,
                Type = ChatType.Group,
                CreatedAt = DateTimeOffset.UtcNow
            };

            await _meetings.AddAsync(meeting, ct);
            await _chats.AddAsync(chat, ct);

            await _meetings.SaveChangesAsync(ct);
            await _chats.SaveChangesAsync(ct);

            var realtimeToSend = new List<(Guid userId, NotificationDto dto)>();

            if (req.InvitedUserIds is { Count: > 0 })
            {
                foreach (var invited in req.InvitedUserIds.Distinct())
                {
                    if (invited == Guid.Empty || invited == userId) continue;

                    var existing = await _invites.GetByMeetingAndUserAsync(meetingId, invited, ct);
                    if (existing != null && existing.Status == MeetingInviteStatus.Pending)
                        continue;

                    var invite = existing ?? new MeetingInvitation
                    {
                        Id = Guid.NewGuid(),
                        MeetingId = meetingId,
                        InvitedUserId = invited,
                        InvitedByUserId = userId,
                        CreatedAt = DateTimeOffset.UtcNow
                    };

                    invite.InvitedByUserId = userId;
                    invite.Status = MeetingInviteStatus.Pending;
                    invite.RespondedAt = null;

                    if (existing == null)
                        await _invites.AddAsync(invite, ct);

                    var notif = new UserNotification
                    {
                        Id = Guid.NewGuid(),
                        UserId = invited,
                        Type = NotificationType.MeetingInvite,
                        Title = "Zahtev za sastanak",
                        Body = $"Pozvani ste na sastanak: {meeting.Title}",
                        IsRead = false,
                        CreatedAt = DateTimeOffset.UtcNow,
                        MeetingId = meetingId,
                        MeetingInviteId = invite.Id
                    };

                    await _notifs.AddAsync(notif, ct);

                    realtimeToSend.Add((
                        invited,
                        new NotificationDto(
                            notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                            notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId
                        )
                    ));
                }

                await _invites.SaveChangesAsync(ct);
                await _notifs.SaveChangesAsync(ct);
            }

            foreach (var (targetUserId, dto) in realtimeToSend)
                await _realtime.NotifyNotificationAsync(targetUserId, dto, ct);

            return meetingId;
        }

        public async Task<MeetingDetailsDto> GetDetailsAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            var isParticipant = meeting.IsPublic || meeting.Participants.Any(p => p.UserId == userId);
            if (!isParticipant)
                throw new UnauthorizedAccessException("No access to this meeting.");

            var organizerName = meeting.Organizer == null ? "Organizator" : $"{meeting.Organizer.FirstName} {meeting.Organizer.LastName}".Trim();

            if (string.IsNullOrWhiteSpace(organizerName))
                organizerName = meeting.Organizer?.Email ?? "Organizator";

            return new MeetingDetailsDto(
                meeting.Id,
                meeting.Title,
                meeting.StartsAt,
                meeting.Location,
                meeting.Description,
                meeting.IsPublic,
                meeting.OrganizerId,
                organizerName,
                meeting.Chat.Id,
                meeting.ActivityTypeOptionId
            );
        }

        public async Task<List<MeetingListItemDto>> GetMyMeetingsAsync(Guid userId, CancellationToken ct)
        {
            var meetings = await _meetings.GetMyMeetingsAsync(userId, ct);

            return meetings.Select(m => new MeetingListItemDto(
                m.Id,
                m.Title,
                m.StartsAt,
                m.Location
            )).ToList();
        }

        public async Task UpdateAsync(Guid meetingId, Guid userId, UpdateMeetingRequest req, CancellationToken ct)
        {
            if (string.IsNullOrWhiteSpace(req.Title))
                throw new ArgumentException("Title required.");
            if (string.IsNullOrWhiteSpace(req.Location))
                throw new ArgumentException("Location required.");

            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != userId)
                throw new UnauthorizedAccessException("Only organizer can edit this meeting.");

            meeting.Title = req.Title.Trim();
            meeting.StartsAt = req.StartsAt.ToUniversalTime();
            meeting.Location = req.Location.Trim();
            meeting.Description = string.IsNullOrWhiteSpace(req.Description) ? null : req.Description.Trim();
            meeting.IsPublic = req.IsPublic;
            meeting.ActivityTypeOptionId = req.ActivityTypeOptionId;

            if (meeting.Chat != null)
                meeting.Chat.Title = meeting.Title;

            await _meetings.SaveChangesAsync(ct);

            var recipientIds = meeting.Participants
                .Select(p => p.UserId)
                .Where(id => id != meeting.OrganizerId)
                .Distinct()
                .ToList();

            if (recipientIds.Count == 0) return;

            var realtimeToSend = new List<(Guid userId, NotificationDto dto)>();

            foreach (var targetUserId in recipientIds)
            {
                var notif = new UserNotification
                {
                    Id = Guid.NewGuid(),
                    UserId = targetUserId,
                    Type = NotificationType.MeetingUpdated,
                    Title = "Izmena sastanka ✏️",
                    Body = $"Sastanak \"{meeting.Title}\" je izmenjen. Proveri detalje.",
                    IsRead = false,
                    CreatedAt = DateTimeOffset.UtcNow,
                    MeetingId = meeting.Id,
                    ChatId = meeting.Chat?.Id
                };

                await _notifs.AddAsync(notif, ct);

                realtimeToSend.Add((
                    targetUserId,
                    new NotificationDto(
                        notif.Id, notif.Type, notif.Title, notif.Body, notif.IsRead, notif.CreatedAt,
                        notif.MeetingId, notif.MeetingInviteId, notif.ChatId, notif.ChatMessageId
                    )
                ));
            }

            await _notifs.SaveChangesAsync(ct);

            foreach (var (targetUserId, dto) in realtimeToSend)
                await _realtime.NotifyNotificationAsync(targetUserId, dto, ct);
        }

        public Task<List<MeetingListItemDto>> GetMyPastMeetingsAsync(Guid userId, CancellationToken ct)
            => _meetings.GetMyPastMeetingsAsync(userId, DateTimeOffset.UtcNow, ct);

        public async Task<List<PublicMeetingListItemDto>> GetPublicMeetingsAsync(Guid userId, CancellationToken ct = default)
        {
            var list = await _meetings.GetPublicMeetingsAsync(ct);

            var now = DateTimeOffset.UtcNow;

            return list
                .Where(m => m.StartsAt > now)
                .Where(m => !m.Participants.Any(p => p.UserId == userId))
                .Select(m =>
                {
                    var count = m.Participants.Count;
                    var hasFree = m.MaxParticipants == null || count < m.MaxParticipants.Value;

                    return new PublicMeetingListItemDto(
                        m.Id,
                        m.Title,
                        m.StartsAt,
                        m.Location,
                        m.MaxParticipants,
                        count,
                        hasFree
                    );
                })
                .Where(x => x.HasFreeSpots) // only not full
                .ToList();
        }

        public async Task DeleteAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != userId)
                throw new UnauthorizedAccessException("Only organizer can delete this meeting.");

            await _notifs.DeleteForMeetingAsync(meetingId, ct); // implementiramo dole

            await _invites.DeleteForMeetingAsync(meetingId, ct);

            if (meeting.Chat != null)
                await _chats.DeleteByMeetingIdAsync(meetingId, ct);

            await _meetings.DeleteAsync(meeting, ct);

            await _meetings.SaveChangesAsync(ct);
            await _invites.SaveChangesAsync(ct);
            await _notifs.SaveChangesAsync(ct);
            await _chats.SaveChangesAsync(ct);

        }

    }
}
