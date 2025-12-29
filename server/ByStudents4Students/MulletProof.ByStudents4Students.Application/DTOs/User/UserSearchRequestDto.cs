using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserSearchRequestDto
    {
        public Guid? UniversityId { get; set; }
        public Guid? FacultyId { get; set; }
        public string? City { get; set; }
        public Gender? Gender { get; set; }
        public Guid? StudyYearId { get; set; }

        // Subject / course (Option)
        public int? OptionId { get; set; }
    }
}
