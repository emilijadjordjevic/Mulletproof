using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Meetings
{
    public class Meeting
    {
        public Guid Id { get; set; }

        public Guid OrganizerId { get; set; }
        public User Organizer { get; set; } = null!;

        public string Title { get; set; } = null!;
        public DateTimeOffset StartsAt { get; set; }
        public string Location { get; set; } = null!;
        public string? Description { get; set; }
        public bool IsPublic { get; set; }

        public int ActivityTypeOptionId { get; set; }
        public Option ActivityOption { get; set; } = null!;

        //public Guid ChatId { get; set; }
        public Chats.Chat Chat { get; set; } = null!;
        public int? MaxParticipants { get; set; }

        public bool IsOnline { get; set; }
        public string? OnlineMeetingUrl { get; set; }
        public string? ImageUrl { get; set; }
        public int DurationMinutes { get; set; } = 60;

        public ICollection<MeetingParticipant> Participants { get; set; } = new List<MeetingParticipant>();
        public ICollection<MeetingInvitation> Invites { get; set; } = new List<MeetingInvitation>();
    }
}