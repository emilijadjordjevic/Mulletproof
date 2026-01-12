using MulletProof.ByStudents4Students.Application.DTOs.Statistics;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserActivityService : IUserActivityService
    {
        private readonly IUserActivityRepository _repository;

        public UserActivityService(IUserActivityRepository repository)
        {
            _repository = repository;
        }

        public Task<IReadOnlyList<UserActivityHistoryDto>> GetHistoryAsync(Guid userId)
            => _repository.GetActivityHistoryAsync(userId);

        public Task<UserStatisticsDto> GetStatisticsAsync(Guid userId)
            => _repository.GetStatisticsAsync(userId);

        public Task SetFeedbackAsync(Guid userId, Guid eventId, bool wasUseful)
            => _repository.SetEventFeedbackAsync(userId, eventId, wasUseful);
    }

}
