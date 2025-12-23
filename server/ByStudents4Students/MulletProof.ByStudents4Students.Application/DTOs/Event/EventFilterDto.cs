namespace MulletProof.ByStudents4Students.Application.DTOs.Event
{
    public class EventFilterDto
    {
        public Guid? UniversityId { get; set; }
        public Guid? FacultyId { get; set; }
        public Guid? StudyProgramId { get; set; }
        public Guid? StudyYearId { get; set; }

        public List<int>? OptionIds { get; set; }

        public DateTime? FromDate { get; set; }
        public DateTime? ToDate { get; set; }
    }
}
