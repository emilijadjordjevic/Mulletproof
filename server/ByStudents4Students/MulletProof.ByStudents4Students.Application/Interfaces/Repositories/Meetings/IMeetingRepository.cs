using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings
{
    public interface IMeetingRepository
    {
        Task<List<Meeting>> GetMyMeetingsAsync(Guid userId, CancellationToken ct);
        Task<Meeting?> GetByIdAsync(Guid id, CancellationToken ct);
        Task AddAsync(Meeting meeting, CancellationToken ct);
        Task SaveChangesAsync(CancellationToken ct);
        Task<List<MeetingListItemDto>> GetMyPastMeetingsAsync(Guid userId, DateTimeOffset nowUtc, CancellationToken ct = default);
        Task<List<Meeting>> GetPublicMeetingsAsync(CancellationToken ct);
        Task DeleteAsync(Meeting meeting, CancellationToken ct);
        Task<List<Meeting>> GetRecentMeetingsForUserAsync(Guid userId, int count, CancellationToken ct);
        Task<List<Meeting>> GetMyMeetingsUpcomingAsync(Guid userId, DateTimeOffset now, CancellationToken ct = default);
        Task<List<Meeting>> GetMyMeetingsPastAsync(Guid userId, DateTimeOffset now, CancellationToken ct = default);
        Task<Meeting?> GetByIdWithInvitesAsync(Guid meetingId, CancellationToken ct = default);

        Task<bool> IsParticipantAsync(Guid meetingId, Guid userId, CancellationToken ct);
        Task<int> CountForUserAsync(Guid userId, CancellationToken ct);
        Task<List<MeetingParticipantDto1>> GetParticipantsAsync(Guid meetingId, Guid currentUserId, CancellationToken ct);
        Task<List<Meeting>> GetUpcomingMeetingsInRangeAsync(DateTimeOffset startTime, DateTimeOffset endTime, CancellationToken ct);
        Task<bool> HasMeetingAtTimeAsync(Guid userId, DateTimeOffset startsAt, DateTimeOffset endsAt, Guid? excludeMeetingId, CancellationToken ct);
    }
}
