using MulletProof.ByStudents4Students.Domain.Entities.Chats.Enum;

namespace MulletProof.ByStudents4Students.Domain.Entities.Chats
{
    public class ChatMember
    {
        public Guid ChatId { get; set; }
        public Chat Chat { get; set; } = null!;

        public Guid UserId { get; set; }
        public ChatMemberRole Role { get; set; }

        public DateTimeOffset JoinedAt { get; set; }
        public DateTimeOffset? LeftAt { get; set; }

        public DateTimeOffset? LastReadAt { get; set; }
    }
}