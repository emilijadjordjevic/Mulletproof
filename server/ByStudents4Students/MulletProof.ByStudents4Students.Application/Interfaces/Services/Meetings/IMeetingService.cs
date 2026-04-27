using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.DTOs.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings
{
        public interface IMeetingService
        {
                Task<List<MeetingListItemDto>> GetMyMeetingsAsync(Guid userId, CancellationToken ct = default);
                Task<MeetingDetailsDto> GetDetailsAsync(Guid meetingId, Guid userId, CancellationToken ct = default);
                Task<Guid> CreateAsync(Guid userId, CreateMeetingRequest req, CancellationToken ct = default);
                Task UpdateAsync(Guid meetingId, Guid userId, UpdateMeetingRequest req, CancellationToken ct = default);
                Task<List<PublicMeetingListItemDto>> GetPublicMeetingsAsync(Guid userId, CancellationToken ct = default);

                Task<List<MeetingListItemDto>> GetMyPastMeetingsAsync(Guid userId, CancellationToken ct = default);
                Task DeleteAsync(Guid meetingId, Guid userId, CancellationToken ct);

                Task<List<MeetingListItemDto>> GetMyMeetingsUpcomingAsync(Guid userId, CancellationToken ct);
                Task<List<MeetingListItemDto>> GetMyMeetingsPastAsync(Guid userId, CancellationToken ct);
                Task<MeetingDetailsDto> GetMeetingDetailsAsync(Guid meetingId, CancellationToken ct);

                Task UploadImageAsync(Guid meetingId, Guid userId, IFormFile image, CancellationToken ct);
                Task AddInvitesAsync(Guid meetingId, Guid organizerId, AddMeetingInvitesRequest req, CancellationToken ct);
                Task<int> GetMeetingCountForUserAsync(Guid userId, CancellationToken ct);
                Task<List<MeetingParticipantDto1>> GetMeetingParticipantsAsync(Guid meetingId, Guid currentUserId, CancellationToken ct);
                Task<List<RecommendedUserDto>> GetRecommendedUsersAsync(Guid organizerId, int activityTypeOptionId, CancellationToken ct);
                Task<List<MeetingListItemDto>> GetTodaysMeetingsAsync(Guid userId, CancellationToken ct);
                Task<CalendarViewDto> GetCalendarViewAsync(Guid userId, DateTimeOffset startDate, DateTimeOffset endDate, CancellationToken ct);
                Task<List<MeetingConflictDto>> GetScheduleConflictsAsync(Guid userId, DateTimeOffset startsAt, TimeSpan duration, CancellationToken ct);
                Task<bool> HasScheduleConflictAsync(Guid userId, DateTimeOffset startsAt, TimeSpan duration, Guid? excludeMeetingId, CancellationToken ct);
                Task CancelMeetingAsync(Guid meetingId, Guid userId, string? reason, CancellationToken ct);
                Task LeaveMeetingAsync(Guid meetingId, Guid userId, CancellationToken ct);
        }
}
