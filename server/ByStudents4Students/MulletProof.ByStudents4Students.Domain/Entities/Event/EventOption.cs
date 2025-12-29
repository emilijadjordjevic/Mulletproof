using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Domain.Entities.Event
{
    public class EventOption
    {
        public Guid EventId { get; set; }
        public Event Event { get; set; } = null!;

        public int OptionId { get; set; }
        public Option Option { get; set; } = null!;
    }

}
