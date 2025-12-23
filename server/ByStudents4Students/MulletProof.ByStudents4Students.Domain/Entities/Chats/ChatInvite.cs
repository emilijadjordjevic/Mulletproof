using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Chats
{
    public class ChatInvite
    {
        public Guid Id { get; set; }

        public Guid ChatId { get; set; }
        public Chat Chat { get; set; } = null!;

        public Guid InvitedUserId { get; set; }
        public Guid InvitedByUserId { get; set; }

        public ChatInviteStatus Status { get; set; }
        public DateTimeOffset CreatedAt { get; set; }
        public DateTimeOffset? RespondedAt { get; set; }
    }
}