namespace MulletProof.ByStudents4Students.Domain.Entities
{
    public class Option
    {
        public int Id { get; set; }

        public string Name { get; set; } = null!;
        public string ImageUrl { get; set; } = null!;

        public int CategoryId { get; set; }
        public Category Category { get; set; } = null!;
    }
}