using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UpdateUserProfileDto
    {
        public string? FirstName { get; set; }
        public string? LastName { get; set; }

        public Gender? Gender { get; set; }
        public string? City { get; set; }

        public Guid? StudyProgramId { get; set; }
        public Guid? StudyYearId { get; set; }
    }
}