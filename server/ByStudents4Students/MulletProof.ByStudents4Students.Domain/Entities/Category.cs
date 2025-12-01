namespace MulletProof.ByStudents4Students.Domain.Entities
{
    public class Category
    {
        public int Id { get; set; }

        public string Name { get; set; } = null!;
        public ICollection<Option> Options { get; set; } = new List<Option>();
    }
}