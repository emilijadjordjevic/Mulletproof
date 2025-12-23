namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public class ChatInviteDto
    {
        public Guid Id { get; set; }
        public Guid ChatId { get; set; }
        public Guid InvitedUserId { get; set; }
        public Guid InvitedByUserId { get; set; }
        public int Status { get; set; }
        public DateTimeOffset CreatedAt { get; set; }
    }
}