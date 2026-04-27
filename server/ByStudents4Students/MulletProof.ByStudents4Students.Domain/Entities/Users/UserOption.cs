using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Domain.Entities.Users
{
    public class UserOption
    {
        public Guid UserId { get; set; }
        public User User { get; set; }
        public int OptionId { get; set; }
        public Option Option { get; set; }
    }
}