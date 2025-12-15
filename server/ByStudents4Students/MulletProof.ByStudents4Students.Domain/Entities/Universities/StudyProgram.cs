namespace MulletProof.ByStudents4Students.Domain.Entities.Universities
{
    public class StudyProgram
    {
        public Guid Id { get; set; }
        public string Name { get; set; }

        public Guid FacultyId { get; set; }
        public Faculty Faculty { get; set; }

        public ICollection<StudyYear> Years { get; set; }
    }
}