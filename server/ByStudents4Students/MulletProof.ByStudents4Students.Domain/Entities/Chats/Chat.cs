using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Chats
{
    public class Chat
    {
        public Guid Id { get; set; }
        public ChatType Type { get; set; }
        public string? Title { get; set; }
        public DateTimeOffset CreatedAt { get; set; }

        public Guid MeetingId { get; set; } 
        public Meetings.Meeting Meeting { get; set; } = null!;

        public ICollection<ChatMember> Members { get; set; } = new List<ChatMember>();
        public ICollection<ChatMessage> Messages { get; set; } = new List<ChatMessage>();
        public ICollection<ChatInvite> Invites { get; set; } = new List<ChatInvite>();
    }
}