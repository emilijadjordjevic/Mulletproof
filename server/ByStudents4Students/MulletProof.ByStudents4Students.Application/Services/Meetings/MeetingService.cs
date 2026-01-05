using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Application.Services.Meetings
{
    public class MeetingService : IMeetingService
    {
        private readonly IMeetingRepository _meetings;
        private readonly IChatService _chatService;

        public MeetingService(IMeetingRepository meetings, IChatService chatService)
        {
            _meetings = meetings;
            _chatService = chatService;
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

            await _meetings.AddAsync(meeting, ct);
            await _meetings.SaveChangesAsync(ct);

            var chatId = await _chatService.CreateMeetingChatAsync(meeting.Id, meeting.Title, ct);

            if (req.InvitedUserIds is { Count: > 0 })
            {
                foreach (var invited in req.InvitedUserIds.Distinct())
                {
                    await _chatService.InviteAsync(chatId, new InviteToChatRequest { InvitedUserId = invited });
                }
            }

            return meeting.Id;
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
