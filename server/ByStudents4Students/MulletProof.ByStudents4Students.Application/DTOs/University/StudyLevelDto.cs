using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Application.DTOs.University
{
    public class StudyLevelDto
    {
        public Guid Id { get; set; }
        public string Code { get; set; } = null!;
        public int YearNumber { get; set; }
        public StudyLevel Level { get; set; }
    }
}