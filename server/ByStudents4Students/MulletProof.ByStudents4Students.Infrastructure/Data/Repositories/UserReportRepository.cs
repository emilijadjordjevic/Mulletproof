using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserReportRepository : IUserReportRepository
    {
        private readonly ApplicationDbContext _context;

        public UserReportRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task AddAsync(UserReport report)
        {
            _context.UserReports.Add(report);
            await _context.SaveChangesAsync();
        }

        public async Task<bool> ExistsAsync(Guid reporterId, Guid reportedUserId)
        {
            return await _context.UserReports.AnyAsync(r =>
                r.ReporterUserId == reporterId &&
                r.ReportedUserId == reportedUserId);
        }

        public async Task<List<Guid>> GetReportedUserIdsByUserAsync(Guid reporterId)
        {
            return await _context.UserReports
                .Where(r => r.ReporterUserId == reporterId)
                .Select(r => r.ReportedUserId)
                .ToListAsync();
        }
    }

}
