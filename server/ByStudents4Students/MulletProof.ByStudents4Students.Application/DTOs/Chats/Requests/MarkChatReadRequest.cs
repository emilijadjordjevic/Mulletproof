namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests
{
    public class MarkChatReadRequest
    {
        public Guid ChatId { get; set; }
        public DateTimeOffset ReadAt { get; set; }
    }
}