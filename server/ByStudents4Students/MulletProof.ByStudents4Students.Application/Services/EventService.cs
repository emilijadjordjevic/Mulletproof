using AutoMapper;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Services
{
    internal class EventService : IEventService
    {
        private readonly IEventRepository _eventRepository;
        private readonly ICategoryRepository _categoryRepository;
        private readonly IMapper _mapper;

        public EventService(IEventRepository eventRepository, ICategoryRepository categoryRepository, IMapper mapper)
        {
            _eventRepository = eventRepository;
            _categoryRepository = categoryRepository;
            _mapper = mapper;
        }

        public async Task<Guid> CreateAsync(CreateEventDto dto, Guid userId)
        {
            if (dto.EndTime.HasValue && dto.EndTime <= dto.StartTime)
                throw new Exception("End time must be after start time.");

            var options = await _categoryRepository.GetOptionsByIdsAsync(dto.OptionIds);

            if (options.Count != dto.OptionIds.Count)
                throw new Exception("One or more options do not exist.");

            var @event = new Event
            {
                Title = dto.Title,
                Description = dto.Description,
                StartTime = dto.StartTime,
                EndTime = dto.EndTime,
                Location = dto.Location,
                CreatedByUserId = userId,
                UniversityId = dto.UniversityId,
                FacultyId = dto.FacultyId,
                StudyProgramId = dto.StudyProgramId,
                StudyYearId = dto.StudyYearId
            };

            foreach (var option in options)
            {
                @event.EventOptions.Add(new EventOption
                {
                    EventId = @event.Id,
                    OptionId = option.Id
                });
            }

            await _eventRepository.AddAsync(@event);

            return @event.Id;
        }

        public async Task<EventDetailsDto> GetByIdAsync(Guid id)
        {
            var @event = await _eventRepository.GetByIdAsync(id);

            if (@event == null)
                throw new Exception("Event not found.");

            return _mapper.Map<EventDetailsDto>(@event);
        }

        public async Task<List<EventDetailsDto>> GetFilteredAsync(EventFilterDto filter)
        {
            var events = await _eventRepository.GetFilteredAsync(filter);
            return _mapper.Map<List<EventDetailsDto>>(events);
        }
    }
}
