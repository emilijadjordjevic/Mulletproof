using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserReportService
    {
        Task ReportUserAsync(Guid reporterId, Guid reportedUserId, UserReportReason reason, string? description);
    }

}
