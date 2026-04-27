using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserProfileDto
    {
        public Guid Id { get; set; }
        public string? FirstName { get; set; }
        public string? LastName { get; set; }
        public string? ProfileImageUrl { get; set; }
        public Gender? Gender { get; set; }
        public string? City { get; set; }

        public Guid? UniversityId { get; set; }
        public string? UniversityName { get; set; }

        public Guid? FacultyId { get; set; }
        public string? FacultyName { get; set; }

        public Guid? StudyProgramId { get; set; }
        public string? StudyProgramName { get; set; }

        public Guid? StudyYearId { get; set; }
        public string? StudyYearCode { get; set; }

        public UserStatus Status;
        public DateTime? StatusUpdatedAt { get; private set; }
    }
}