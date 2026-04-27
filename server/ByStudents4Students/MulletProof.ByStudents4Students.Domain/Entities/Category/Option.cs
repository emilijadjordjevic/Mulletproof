using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Category
{
    public class Option
    {
        public int Id { get; set; }

        public string Name { get; set; } = null!;
        public string ImageUrl { get; set; } = null!;

        public int CategoryId { get; set; }
        public Category Category { get; set; } = null!;
        public ICollection<UserOption> UserOptions { get; set; } = new List<UserOption>();
    }
}