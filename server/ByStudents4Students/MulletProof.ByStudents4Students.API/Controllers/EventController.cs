using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/events")]
    public class EventController : Controller
    {
        private readonly IEventService _eventService;
        private readonly IUserEventService _userEventService;


        public EventController(IEventService eventService, IUserEventService userEventService)
        {
            _eventService = eventService;
            _userEventService = userEventService;
        }

        [HttpPost]
        public async Task<IActionResult> Create(Guid userId, CreateEventDto dto)
        {
            var eventId = await _eventService.CreateAsync(dto, userId);
            return Ok(eventId);
        }

        [HttpGet("{id}")]
        public async Task<IActionResult> GetById(Guid id)
        {
            var result = await _eventService.GetByIdAsync(id);
            return Ok(result);
        }

        [HttpGet]
        public async Task<IActionResult> GetFiltered([FromQuery] EventFilterDto filter)
        {
            var userId = User.GetUserId();
            var result = await _eventService.GetFilteredAsync(filter, userId);
            return Ok(result);
        }

        [HttpPost("{id}/attend")]
        public async Task<IActionResult> Attend(Guid id)
        {
            var userId = User.GetUserId();
            await _userEventService.AttendAsync(id, userId);
            return Ok();
        }

        [HttpDelete("{id}/leave")]
        public async Task<IActionResult> Leave(Guid id)
        {
            var userId = User.GetUserId();
            await _userEventService.LeaveAsync(id, userId);
            return Ok();
        }

        [Authorize]
        [HttpPut("{id}/image")]
        public async Task<IActionResult> UploadEventImage(Guid id, IFormFile file)
        {
            var url = await _eventService.UploadEventImageAsync(id, file);
            return Ok(new { ImageUrl = url });
        }

        [HttpGet("my")]
        public async Task<IActionResult> GetMyEvents()
        {
            var userId = User.GetUserId();
            var result = await _eventService.GetMyEventsAsync(userId);
            return Ok(result);
        }

    }
}
