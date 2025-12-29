using MulletProof.ByStudents4Students.Application.DTOs.Other;

namespace MulletProof.ByStudents4Students.Application.DTOs.Event
{
    public class EventDetailsDto
    {
        public Guid Id { get; set; }

        public string Title { get; set; } = null!;
        public string? Description { get; set; }

        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }

        public string? Location { get; set; }

        public Guid CreatedByUserId { get; set; }

        public Guid? UniversityId { get; set; }
        public Guid? FacultyId { get; set; }
        public Guid? StudyProgramId { get; set; }
        public Guid? StudyYearId { get; set; }

        public List<OptionDto> Options { get; set; } = new();

        public int AttendeeCount { get; set; }
    }

}
