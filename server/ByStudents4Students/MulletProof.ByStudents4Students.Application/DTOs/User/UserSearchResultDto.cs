namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserSearchResultDto
    {
        public Guid Id { get; set; }
        //public string? Username { get; set; }
        public string? FirstName { get; set; }
        public string? LastName { get; set; }
        public string? City { get; set; }
        public string? Gender { get; set; }
        public string? ProfileImageUrl { get; set; }

        // Fakultet i Univerzitet
        public Guid? UniversityId { get; set; }
        public string? UniversityName { get; set; }
        public Guid? FacultyId { get; set; }
        public string? FacultyName { get; set; }

        // Program i Godina
        public Guid? StudyProgramId { get; set; }
        public string? StudyProgramName { get; set; }
        public Guid? StudyYearId { get; set; }
        public string? StudyYearCode { get; set; }
    }
}
