using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class ReportUserRequestDto
    {
        public UserReportReason Reason { get; set; }
        public string? Description { get; set; }
    }

}
