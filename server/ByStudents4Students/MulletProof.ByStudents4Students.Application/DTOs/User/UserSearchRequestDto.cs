using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserSearchRequestDto
    {
        public Guid? UniversityId { get; set; }
        public Guid? FacultyId { get; set; }
        public string? City { get; set; }
        public Gender? Gender { get; set; }
        public Guid? StudyYearId { get; set; }

        public int? OptionId { get; set; }
    }
}
