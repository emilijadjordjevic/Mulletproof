namespace MulletProof.ByStudents4Students.Domain.Entities.Universities
{
    public class Faculty
    {
        public Guid Id { get; set; }
        public string Name { get; set; }

        public string EmailDomain { get; set; } = null!;

        public Guid UniversityId { get; set; }
        public University University { get; set; } = null!;

        public ICollection<StudyProgram> StudyPrograms { get; set; }
    }
}