namespace MulletProof.ByStudents4Students.Application.DTOs.Event
{
    public class CreateEventDto
    {
        public string Title { get; set; } = null!;
        public string? Description { get; set; }

        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }

        public string? Location { get; set; }

        public string? ImageUrl { get; set; }

        public List<int> OptionIds { get; set; } = new();
    }
}
