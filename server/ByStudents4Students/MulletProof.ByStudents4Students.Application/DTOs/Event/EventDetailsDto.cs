using MulletProof.ByStudents4Students.Application.DTOs.Auth;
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

        public string? ImageUrl { get; set; }

        public Guid CreatedByUserId { get; set; }
        public AtendeeDto Organizer { get; set; } = null!;

        public List<OptionDto> Options { get; set; } = new();

        public int AttendeeCount { get; set; }
        public List<AtendeeDto> Attendees { get; set; } = new();
    }

}
