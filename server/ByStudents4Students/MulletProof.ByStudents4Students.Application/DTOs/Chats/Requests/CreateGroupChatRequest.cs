namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests
{
    public class CreateGroupChatRequest
    {
        public string Title { get; set; } = string.Empty;
        public List<Guid> InitialMemberUserIds { get; set; } = new();
    }
}