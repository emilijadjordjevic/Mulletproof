namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record PublicMeetingListItemDto(
       Guid Id,
       string Title,
       DateTimeOffset StartsAt,
       string Location,
       int? MaxParticipants,
       int ParticipantsCount,
       bool HasFreeSpots
   );
}
