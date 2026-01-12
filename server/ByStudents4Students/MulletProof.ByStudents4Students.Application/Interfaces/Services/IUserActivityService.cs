using MulletProof.ByStudents4Students.Application.DTOs.Statistics;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserActivityService
    {
        Task<IReadOnlyList<UserActivityHistoryDto>> GetHistoryAsync(Guid userId);
        Task<UserStatisticsDto> GetStatisticsAsync(Guid userId);
        Task SetFeedbackAsync(Guid userId, Guid eventId, bool wasUseful);
    }
}
