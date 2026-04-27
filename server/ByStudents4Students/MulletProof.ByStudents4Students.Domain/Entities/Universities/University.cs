namespace MulletProof.ByStudents4Students.Domain.Entities.Universities
{
    public class University
    {
        public Guid Id { get; set; }
        public string Name { get; set; }

        public ICollection<Faculty> Faculties { get; set; }
    }
}
