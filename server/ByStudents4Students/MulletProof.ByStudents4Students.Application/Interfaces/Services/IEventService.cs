using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Event;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IEventService
    {
        Task<Guid> CreateAsync(CreateEventDto dto, Guid userId);
        Task<EventDetailsDto> GetByIdAsync(Guid id);
        Task<List<EventDetailsDto>> GetFilteredAsync(EventFilterDto filter);
        Task<string> UploadEventImageAsync(Guid eventId, IFormFile file);
    }
}
