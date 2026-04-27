namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    //public record MeetingDetailsDto(
    //    Guid Id,
    //    string Title,
    //    DateTimeOffset StartsAt,
    //    string Location,
    //    string? Description,
    //    bool IsPublic,
    //    Guid OrganizerId,
    //    string OrganizerName,
    //    Guid ChatId,
    //    int ActivityTypeOptionId
    //);
    public class MeetingDetailsDto
    {
        public string Id { get; set; } = null!;
        public string OrganizerId { get; set; } = null!;
        public string OrganizerName { get; set; } = null!;
        public string Title { get; set; } = null!;
        public string StartsAt { get; set; } = null!;
        public string Location { get; set; } = null!;
        public string? Description { get; set; }
        public bool IsPublic { get; set; }
        public int ActivityTypeOptionId { get; set; }
        public string ChatId { get; set; } = null!;
        public int? MaxParticipants { get; set; }
        public int CurrentParticipantsCount { get; set; }
        public bool IsOnline { get; set; }
        public string ImageUrl { get; set; } = "";
        public string? OnlineMeetingUrl { get; set; }
        public List<MeetingParticipantDto> Participants { get; set; } = new();
        public List<PendingInvitationDto> PendingInvitations { get; set; } = new();
    }
}