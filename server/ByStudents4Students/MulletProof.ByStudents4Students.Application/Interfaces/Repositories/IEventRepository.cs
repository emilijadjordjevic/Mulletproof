using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IEventRepository
    {
        Task AddAsync(Event @event);
        Task<Event?> GetByIdAsync(Guid id);
        Task<List<Event>> GetFilteredAsync(EventFilterDto filter, Guid userId);
        Task UpdateAsync(Event @event);
        Task<List<Event>> GetMyEventsAsync(Guid userId);
    }
}
