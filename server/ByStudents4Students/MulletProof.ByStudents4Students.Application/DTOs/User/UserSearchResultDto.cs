namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserSearchResultDto
    {
        public Guid UserId { get; set; }
        public string? Username { get; set; }
        public string? City { get; set; }
        public string? ProfileImageUrl { get; set; }
        public string? UniversityName { get; set; }
        public string? FacultyName { get; set; }
    }
}
