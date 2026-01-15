using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserReportRepository
    {
        Task AddAsync(UserReport report);
        Task<bool> ExistsAsync(Guid reporterId, Guid reportedUserId);
        Task<List<Guid>> GetReportedUserIdsByUserAsync(Guid reporterId);
    }
}
