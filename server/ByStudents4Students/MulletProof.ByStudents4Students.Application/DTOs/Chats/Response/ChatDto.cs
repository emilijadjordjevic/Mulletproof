namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public class ChatDto
    {
        public Guid Id { get; set; }
        public int Type { get; set; }
        public string? Title { get; set; }
        public DateTimeOffset CreatedAt { get; set; }
    }
}