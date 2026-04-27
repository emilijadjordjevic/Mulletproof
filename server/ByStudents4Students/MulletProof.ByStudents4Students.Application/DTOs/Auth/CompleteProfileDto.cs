using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class CompleteProfileDto
    {
        public string FirstName { get; set; } = null!;
        public string LastName { get; set; } = null!;
        public string City { get; set; } = null!;
        public Guid StudyProgramId { get; set; } // added
        public Guid StudyYearId { get; set; }
        
    }
}