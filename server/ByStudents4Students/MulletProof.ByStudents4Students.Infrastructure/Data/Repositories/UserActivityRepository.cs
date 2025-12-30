using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Statistics;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Common.Exceptions;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserActivityRepository : IUserActivityRepository
    {
        public async Task<IReadOnlyList<UserActivityHistoryDto>> GetActivityHistoryAsync(Guid userId)
        {
            return await _context.UserEvents
                .Where(ue => ue.UserId == userId)
                .Select(ue => new UserActivityHistoryDto
                {
                    EventId = ue.EventId,
                    Title = ue.Event.Title,
                    StartTime = ue.Event.StartTime,
                    EndTime = ue.Event.EndTime,

                    EventType = ue.Event.EventOptions.Any(o =>
                            o.Name == "Coffee" || o.Name == "Movies")
                        ? "Hangout"
                        : "Study",

                    IsGroup = ue.Event.UserEvents.Count > 2,
                    WasUseful = ue.WasUseful
                })
                .OrderByDescending(e => e.StartTime)
                .ToListAsync();
        }

        public async Task<UserStatisticsDto> GetStatisticsAsync(Guid userId)
        {
            var userEvents = _context.UserEvents
                .Where(ue => ue.UserId == userId);

            var total = await userEvents.CountAsync();

            var groupStudy = await userEvents
                .CountAsync(ue =>
                    ue.Event.UserEvents.Count > 2 &&
                    ue.Event.EventOptions.Any(o => o.Name == "Programming" || o.Name == "Physics"));

            var individualStudy = await userEvents
                .CountAsync(ue =>
                    ue.Event.UserEvents.Count <= 2 &&
                    ue.Event.EventOptions.Any(o => o.Name == "Programming" || o.Name == "Physics"));

            var hangout = await userEvents
                .CountAsync(ue =>
                    ue.Event.EventOptions.Any(o => o.Name == "Coffee" || o.Name == "Movies"));

            var mostFrequentTopic = await userEvents
                .SelectMany(ue => ue.Event.EventOptions)
                .GroupBy(o => o.Name)
                .OrderByDescending(g => g.Count())
                .Select(g => g.Key)
                .FirstOrDefaultAsync();

            return new UserStatisticsDto
            {
                TotalEvents = total,
                GroupStudyCount = groupStudy,
                IndividualStudyCount = individualStudy,
                HangoutCount = hangout,
                MostFrequentTopic = mostFrequentTopic,
                UsefulCount = await userEvents.CountAsync(ue => ue.WasUseful == true),
                NotUsefulCount = await userEvents.CountAsync(ue => ue.WasUseful == false)
            };
        }

        public async Task SetEventFeedbackAsync(Guid userId, Guid eventId, bool wasUseful)
        {
            var userEvent = await _context.UserEvents
                .FirstOrDefaultAsync(ue =>
                    ue.UserId == userId && ue.EventId == eventId);

            if (userEvent == null)
                throw new NotFoundException("User is not part of this event");

            userEvent.WasUseful = wasUseful;

            await _context.SaveChangesAsync();
        }
    }
}
