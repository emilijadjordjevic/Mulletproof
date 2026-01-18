namespace MulletProof.ByStudents4Students.Application.DTOs.Event
{
    public class EventFilterDto
    {
        public List<int>? OptionIds { get; set; }

        public DateTime? FromDate { get; set; }
        public DateTime? ToDate { get; set; }
    }
}
