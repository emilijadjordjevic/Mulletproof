using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserReportService : IUserReportService
    {
        private readonly IUserReportRepository _reportRepository;
        private readonly IUserRelationshipRepository _relationshipRepository;

        public UserReportService(
            IUserReportRepository reportRepository,
            IUserRelationshipRepository relationshipRepository)
        {
            _reportRepository = reportRepository;
            _relationshipRepository = relationshipRepository;
        }

        public async Task ReportUserAsync(
            Guid reporterId,
            Guid reportedUserId,
            UserReportReason reason,
            string? description)
        {
            if (reporterId == reportedUserId)
                throw new InvalidOperationException("You cannot report yourself.");

            if (await _reportRepository.ExistsAsync(reporterId, reportedUserId))
                throw new InvalidOperationException("User already reported.");

            if (!await _relationshipRepository.ExistsAsync(
                    reporterId, reportedUserId, UserRelationshipType.Blocked))
            {
                await _relationshipRepository.AddAsync(new UserRelationship
                {
                    SourceUserId = reporterId,
                    TargetUserId = reportedUserId,
                    Type = UserRelationshipType.Blocked
                });
            }

            await _reportRepository.AddAsync(new UserReport
            {
                ReporterUserId = reporterId,
                ReportedUserId = reportedUserId,
                Reason = reason,
                Description = description
            });
        }
    }

}
