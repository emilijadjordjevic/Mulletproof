using System.Globalization;
using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _meetings;
        private readonly IChatRepository _chats;
        private readonly IMeetingInvitationRepository _invites;
        private readonly INotificationRepository _notifs;
        private readonly IRealtimeNotifier _realtime;
        private readonly IImageService _imageService;
        private readonly IChatMemberRepository _chatMembers;

        public MeetingService(
            IMeetingRepository meetings,
            IChatRepository chatService,
            IMeetingInvitationRepository invites,
            INotificationRepository notifs,
            IRealtimeNotifier realtime,
            IImageService imageSevice,
            IChatMemberRepository chatMemberRepository)
        {
            _meetings = meetings;
            _chats = chatService;
            _invites = invites;
            _notifs = notifs;
            _realtime = realtime;
            _imageService = imageSevice;
            _chatMembers = chatMemberRepository;
        }

        public async Task UploadImageAsync(Guid meetingId, Guid userId, IFormFile image, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != userId)
                throw new UnauthorizedAccessException("Only organizer can upload image.");

            var url = await _imageService.UploadImageAsync(image);
            meeting.ImageUrl = url;

            await _meetings.SaveChangesAsync(ct);
        }

        private static DateTimeOffset ParseStartsAtUtc(string startsAt)
        {
            if (string.IsNullOrWhiteSpace(startsAt))
                throw new ArgumentException("StartsAt required.");

            if (!DateTimeOffset.TryParse(
                    startsAt,
                    CultureInfo.InvariantCulture,
                    DateTimeStyles.RoundtripKind,
                    out var dto))
                throw new ArgumentException("StartsAt must be ISO 8601 (e.g. 2026-01-21T18:00:00+01:00).");

            return dto.ToUniversalTime();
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
                ActivityTypeOptionId = req.ActivityTypeOptionId,
                MaxParticipants = req.MaxParticipants,
                IsOnline = req.IsOnline,
                OnlineMeetingUrl = string.IsNullOrWhiteSpace(req.OnlineMeetingUrl) ? null : req.OnlineMeetingUrl.Trim()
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

            await _chatMembers.AddAsync(new ChatMember
            {
                ChatId = chat.Id,
                UserId = userId,
                Role = ChatMemberRole.Admin,
                JoinedAt = DateTimeOffset.UtcNow,
                LeftAt = null,
                LastReadAt = DateTimeOffset.UtcNow
            }, ct);

            await _chatMembers.SaveChangesAsync(ct);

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

                await _chatMembers.SaveChangesAsync(ct);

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

            var organizerName =
                meeting.Organizer == null
                    ? "Organizator"
                    : $"{meeting.Organizer.FirstName} {meeting.Organizer.LastName}".Trim();

            if (string.IsNullOrWhiteSpace(organizerName))
                organizerName = meeting.Organizer?.Email ?? "Organizator";

            var pendingInvites = await _invites.GetPendingForMeetingAsync(meetingId, ct);

            return new MeetingDetailsDto
            {
                Id = meeting.Id.ToString(),
                OrganizerId = meeting.OrganizerId.ToString(),
                OrganizerName = organizerName,

                Title = meeting.Title,
                StartsAt = meeting.StartsAt.ToString("O"),
                Location = meeting.Location,
                Description = meeting.Description,

                IsPublic = meeting.IsPublic,
                ActivityTypeOptionId = meeting.ActivityTypeOptionId,

                ChatId = meeting.Chat?.Id.ToString() ?? "",

                MaxParticipants = meeting.MaxParticipants,
                CurrentParticipantsCount = meeting.Participants.Count,

                IsOnline = meeting.IsOnline,
                OnlineMeetingUrl = meeting.OnlineMeetingUrl,

                Participants = meeting.Participants.Select(p => new MeetingParticipantDto
                {
                    UserId = p.UserId.ToString(),
                    IsOrganizer = p.IsOrganizer,
                    FirstName = p.User?.FirstName ?? "",
                    LastName = p.User?.LastName ?? ""
                }).ToList(),

                PendingInvitations = pendingInvites.Select(i => new PendingInvitationDto
                {
                    InvitationId = i.Id.ToString(),
                    UserId = i.InvitedUserId.ToString(),
                    FirstName = i.InvitedUser?.FirstName ?? "",
                    LastName = i.InvitedUser?.LastName ?? "",
                    CreatedAt = i.CreatedAt.ToString("O")
                }).ToList()
            };
        }

        public async Task<List<MeetingListItemDto>> GetMyMeetingsAsync(Guid userId, CancellationToken ct)
        {
            var meetings = await _meetings.GetMyMeetingsAsync(userId, ct);
            var now = DateTimeOffset.UtcNow;
            return meetings
                .Where(m => m.StartsAt > now) 
                .OrderBy(m => m.StartsAt)
                .Select(m => new MeetingListItemDto(m.Id, m.Title, m.StartsAt, m.Location))
                .ToList();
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
                .Where(x => x.HasFreeSpots)
                .ToList();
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
            meeting.StartsAt = ParseStartsAtUtc(req.StartsAt);
            meeting.Location = req.Location.Trim();
            meeting.Description = string.IsNullOrWhiteSpace(req.Description) ? null : req.Description.Trim();
            meeting.IsPublic = req.IsPublic;
            meeting.ActivityTypeOptionId = req.ActivityTypeOptionId;

            meeting.MaxParticipants = req.MaxParticipants;

            meeting.IsOnline = req.IsOnline;
            meeting.OnlineMeetingUrl = string.IsNullOrWhiteSpace(req.OnlineMeetingUrl) ? null : req.OnlineMeetingUrl.Trim();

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

        public async Task AddInvitesAsync(Guid meetingId, Guid organizerId, AddMeetingInvitesRequest req, CancellationToken ct)
        {
            if (req.InvitedUserIds == null || req.InvitedUserIds.Count == 0) return;

            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != organizerId)
                throw new UnauthorizedAccessException("Only organizer can invite users.");

            foreach (var invited in req.InvitedUserIds.Distinct())
            {
                if (invited == Guid.Empty || invited == organizerId) continue;

                var existing = await _invites.GetByMeetingAndUserAsync(meetingId, invited, ct);
                if (existing != null && existing.Status == MeetingInviteStatus.Pending)
                    continue;

                var invite = existing ?? new MeetingInvitation
                {
                    Id = Guid.NewGuid(),
                    MeetingId = meetingId,
                    InvitedUserId = invited,
                    InvitedByUserId = organizerId,
                    CreatedAt = DateTimeOffset.UtcNow
                };

                invite.InvitedByUserId = organizerId;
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
            }

            await _invites.SaveChangesAsync(ct);
            await _notifs.SaveChangesAsync(ct);
        }

        public async Task DeleteAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            if (meeting.OrganizerId != userId)
                throw new UnauthorizedAccessException("Only organizer can delete this meeting.");

            await _notifs.DeleteForMeetingAsync(meetingId, ct);
            await _invites.DeleteForMeetingAsync(meetingId, ct);

            if (meeting.Chat != null)
                await _chats.DeleteByMeetingIdAsync(meetingId, ct);

            await _meetings.DeleteAsync(meeting, ct);

            await _meetings.SaveChangesAsync(ct);
            await _invites.SaveChangesAsync(ct);
            await _notifs.SaveChangesAsync(ct);
            await _chats.SaveChangesAsync(ct);
        }

        public async Task<int> GetMeetingCountForUserAsync(Guid userId, CancellationToken ct)
        {
            return await _meetings.CountForUserAsync(userId, ct);
        }

        public async Task<List<MeetingParticipantDto1>> GetMeetingParticipantsAsync(Guid meetingId, Guid currentUserId, CancellationToken ct)
        {
            // Ovde možeš dodati i proveru da li sastanak uopšte postoji ako je potrebno
            return await _meetings.GetParticipantsAsync(meetingId, currentUserId, ct);
        }
        public Task<List<RecommendedUserDto>> GetRecommendedUsersAsync(Guid organizerId, int activityTypeOptionId, CancellationToken ct)
            => throw new NotImplementedException();

        public async Task<List<MeetingListItemDto>> GetMyMeetingsUpcomingAsync(Guid userId, CancellationToken ct)
        {
            var now = DateTimeOffset.UtcNow;
            var list = await _meetings.GetMyMeetingsUpcomingAsync(userId, now, ct);

            return list.Select(m => new MeetingListItemDto(
                m.Id, m.Title, m.StartsAt, m.Location, m.ImageUrl
            )).ToList();
        }

        public async Task<List<MeetingListItemDto>> GetMyMeetingsPastAsync(Guid userId, CancellationToken ct)
        {
            var now = DateTimeOffset.UtcNow;
            var list = await _meetings.GetMyMeetingsPastAsync(userId, now, ct);

            return list.Select(m => new MeetingListItemDto(
                m.Id, m.Title, m.StartsAt, m.Location, m.ImageUrl
            )).ToList();
        }

        public async Task<MeetingDetailsDto> GetMeetingDetailsAsync(Guid meetingId, CancellationToken ct)
        {
            var m = await _meetings.GetByIdWithInvitesAsync(meetingId, ct)
                ?? throw new InvalidOperationException("Meeting not found.");

            var pendingInvites = m.Invites
                .Where(i => i.Status == MeetingInviteStatus.Pending)
                .Select(i => new PendingInvitationDto
                {
                    InvitationId = i.Id.ToString(),
                    UserId = i.InvitedUserId.ToString(),
                    FirstName = i.InvitedUser.FirstName,
                    LastName = i.InvitedUser.LastName,
                    CreatedAt = i.CreatedAt.ToString("O")
                })
                .ToList();

            var organizerName = (m.Organizer == null)
                ? "Organizator"
                : $"{m.Organizer.FirstName} {m.Organizer.LastName}".Trim();

            if (string.IsNullOrWhiteSpace(organizerName))
                organizerName = m.Organizer?.Email ?? "Organizator";

            return new MeetingDetailsDto
            {
                Id = m.Id.ToString(),
                OrganizerId = m.OrganizerId.ToString(),
                OrganizerName = organizerName,
                Title = m.Title,
                StartsAt = m.StartsAt.ToString("O"),
                Location = m.Location,
                Description = m.Description,
                IsPublic = m.IsPublic,
                ActivityTypeOptionId = m.ActivityTypeOptionId,
                ChatId = m.Chat?.Id.ToString() ?? "",
                MaxParticipants = m.MaxParticipants,
                CurrentParticipantsCount = m.Participants?.Count ?? 0,
                IsOnline = m.IsOnline,
                OnlineMeetingUrl = m.OnlineMeetingUrl,
                ImageUrl = m.ImageUrl ?? "",
                PendingInvitations = pendingInvites
            };
        }
    }
}