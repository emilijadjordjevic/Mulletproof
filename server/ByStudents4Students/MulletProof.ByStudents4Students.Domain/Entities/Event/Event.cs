using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Domain.Entities.Event
{
    public class Event
    {
        public Guid Id { get; set; } = Guid.NewGuid();

        public string Title { get; set; } = null!;
        public string? Description { get; set; }

        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }

        public string? Location { get; set; }

        public Guid CreatedByUserId { get; set; }
        public User CreatedByUser { get; set; } = null!;

        public Guid? UniversityId { get; set; }
        public Guid? FacultyId { get; set; }
        public Guid? StudyProgramId { get; set; }
        public Guid? StudyYearId { get; set; }

        public DateTime CreatedAt { get; set; } = DateTime.UtcNow;
        public bool IsCanceled { get; set; } = false;

        public ICollection<EventOption> EventOptions { get; set; } = new List<EventOption>();

        public ICollection<UserEvent> UserEvents { get; set; } = new List<UserEvent>();
    }

}
