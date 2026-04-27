namespace MulletProof.ByStudents4Students.Application.DTOs.Statistics
{
    public class UserStatisticsDto
    {
        public int TotalEvents { get; set; }
        public int GroupStudyCount { get; set; }
        public int IndividualStudyCount { get; set; }
        public int HangoutCount { get; set; }

        public string? MostFrequentTopic { get; set; }

        public int UsefulCount { get; set; }
        public int NotUsefulCount { get; set; }
    }

}
