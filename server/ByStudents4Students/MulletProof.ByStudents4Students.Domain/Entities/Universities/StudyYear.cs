namespace MulletProof.ByStudents4Students.Domain.Entities.Universities
{
    public class StudyYear
    {
        public Guid Id { get; set; }

        public Guid StudyProgramId { get; set; }
        public StudyProgram StudyProgram { get; set; }

        public string Code { get; set; } = null!;

        public int YearNumber { get; set; }

        public StudyLevel Level { get; set; }
    }
}