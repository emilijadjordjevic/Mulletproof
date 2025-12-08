namespace MulletProof.ByStudents4Students.Application.DTOs.University
{
    public class UniversityFacultyDto
    {
        public Guid UniversityId { get; set; }
        public string UniversityName { get; set; } = null!;
        public Guid FacultyId { get; set; }
        public string FacultyName { get; set; } = null!;
    }
}