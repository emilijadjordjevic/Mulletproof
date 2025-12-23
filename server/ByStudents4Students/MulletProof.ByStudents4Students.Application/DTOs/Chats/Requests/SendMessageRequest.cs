namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests
{
    public class SendMessageRequest
    {
        public Guid ChatId { get; set; }
        public string Content { get; set; } = string.Empty;
    }
}