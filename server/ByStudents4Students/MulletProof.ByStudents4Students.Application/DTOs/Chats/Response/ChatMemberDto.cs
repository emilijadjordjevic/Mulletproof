namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public class ChatMemberDto
    {
        public Guid UserId { get; set; }
        public int Role { get; set; }
        public DateTimeOffset JoinedAt { get; set; }
        public DateTimeOffset? LastReadAt { get; set; }
    }
}