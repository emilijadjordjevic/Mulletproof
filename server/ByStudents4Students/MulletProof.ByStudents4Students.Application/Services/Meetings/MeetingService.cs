using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings.Enum;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _meetings;
        private readonly IChatRepository _chats;
        private readonly IMeetingInvitationRepository _invites;

        public MeetingService(IMeetingRepository meetings, IChatRepository chatService, IMeetingInvitationRepository invites)
        {
            _meetings = meetings;
            _chats = chatService;
            _invites = invites;
        }
        public async Task<Guid> CreateAsync(Guid userId, CreateMeetingRequest req, CancellationToken ct)
        {
            if (string.IsNullOrWhiteSpace(req.Title)) throw new ArgumentException("Title required.");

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

            Guid meetingId = meeting.Id;
            var chatId = Guid.NewGuid();

            var chat = new Chat
            {
                Id = chatId,
                MeetingId = meetingId,
                Title = req.Title.Trim(),
                Type = ChatType.Group,
                CreatedAt = DateTimeOffset.UtcNow
            };

            await _chats.AddAsync(chat, ct);
            await _meetings.AddAsync(meeting, ct);
            await _meetings.SaveChangesAsync(ct); 
            await _chats.SaveChangesAsync();

            if (req.InvitedUserIds is { Count: > 0 })
            {
                foreach (var invited in req.InvitedUserIds.Distinct())
                {
                    if (invited == Guid.Empty || invited == userId) continue;

                    var existing = await _invites.GetByMeetingAndUserAsync(meetingId, invited, ct);
                    if (existing != null) continue;

                    await _invites.AddAsync(new MeetingInvitation
                    {
                        Id = Guid.NewGuid(),
                        MeetingId = meetingId,
                        InvitedUserId = invited,
                        InvitedByUserId = userId,
                        Status = MeetingInviteStatus.Pending,
                        CreatedAt = DateTimeOffset.UtcNow
                    }, ct);
                }

                await _invites.SaveChangesAsync(ct);
            }

            return meetingId;
        }

        public async Task<MeetingDetailsDto> GetDetailsAsync(Guid meetingId, Guid userId, CancellationToken ct)
        {
            var meeting = await _meetings.GetByIdAsync(meetingId, ct)
                ?? throw new KeyNotFoundException("Meeting not found.");

            var isParticipant = meeting.IsPublic || meeting.Participants.Any(p => p.UserId == userId);
            if (!isParticipant)
                throw new UnauthorizedAccessException("No access to this meeting.");

            return new MeetingDetailsDto(
                meeting.Id,
                meeting.Title,
                meeting.StartsAt,
                meeting.Location,
                meeting.Description,
                meeting.IsPublic,
                meeting.OrganizerId,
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
    }
}
