namespace MulletProof.ByStudents4Students.Application.DTOs.Statistics
{
    public class UserActivityHistoryDto
    {
        public Guid EventId { get; set; }
        public string Title { get; set; } = null!;
        public DateTime StartTime { get; set; }
        public DateTime? EndTime { get; set; }

        public string EventType { get; set; } = null!;
        public bool IsGroup { get; set; }

        public bool? WasUseful { get; set; }
    }
}
