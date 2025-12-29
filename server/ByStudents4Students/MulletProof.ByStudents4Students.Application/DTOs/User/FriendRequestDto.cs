namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class FriendRequestDto
    {
        public Guid SenderId { get; set; }
        public string? Username { get; set; }
        public string? ProfileImageUrl { get; set; }
        public DateTime SentAt { get; set; }
    }
}
