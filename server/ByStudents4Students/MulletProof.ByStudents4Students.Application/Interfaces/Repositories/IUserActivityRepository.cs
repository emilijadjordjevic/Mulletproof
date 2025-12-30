using MulletProof.ByStudents4Students.Application.DTOs.Statistics;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserActivityRepository
    {
        Task<IReadOnlyList<UserActivityHistoryDto>> GetActivityHistoryAsync(Guid userId);
        Task<UserStatisticsDto> GetStatisticsAsync(Guid userId);
        Task SetEventFeedbackAsync(Guid userId, Guid eventId, bool wasUseful);
    }
}
