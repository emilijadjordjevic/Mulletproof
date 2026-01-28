using AutoMapper;
using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class EventService : IEventService
    {
        private readonly IEventRepository _eventRepository;
        private readonly ICategoryRepository _categoryRepository;
        private readonly IMapper _mapper;
        private readonly IImageService _imageService;

        public EventService(IEventRepository eventRepository, ICategoryRepository categoryRepository, IMapper mapper, IImageService imageService)
        {
            _eventRepository = eventRepository;
            _categoryRepository = categoryRepository;
            _mapper = mapper;
            _imageService = imageService;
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
                ImageUrl = dto.ImageUrl,
                CreatedByUserId = userId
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

        public async Task<List<EventDetailsDto>> GetFilteredAsync(EventFilterDto filter, Guid userId)
        {
            var events = await _eventRepository.GetFilteredAsync(filter, userId);
            return _mapper.Map<List<EventDetailsDto>>(events);
        }

        public async Task<string> UploadEventImageAsync(Guid eventId, IFormFile file)
        {
            if (file == null || file.Length == 0)
                throw new BadRequestException("No image uploaded.");

            var @event = await _eventRepository.GetByIdAsync(eventId)
                        ?? throw new NotFoundException("Event not found");

            if (!string.IsNullOrEmpty(@event.ImageUrl))
            {
                await _imageService.DeleteImageAsync(@event.ImageUrl);
            }

            var url = await _imageService.UploadImageAsync(file);
            @event.ImageUrl = url;

            await _eventRepository.UpdateAsync(@event);

            return url;
        }

        public async Task<List<EventDetailsDto>> GetMyEventsAsync(Guid userId)
        {
            var events = await _eventRepository.GetMyEventsAsync(userId);
            return _mapper.Map<List<EventDetailsDto>>(events);
        }
    }
}
