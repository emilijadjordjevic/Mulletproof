using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/meetings")]
    public class MeetingsController : ControllerBase
    {
        private readonly IMeetingService _service;
        public MeetingsController(IMeetingService service) => _service = service;

        [HttpGet("my")]
        public async Task<ActionResult<List<MeetingListItemDto>>> GetMy(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetMyMeetingsAsync(userId, ct));
        }

        [HttpGet("my/upcoming")]
        public async Task<ActionResult<List<MeetingListItemDto>>> GetMyUpcoming(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetMyMeetingsUpcomingAsync(userId, ct));
        }

        [HttpGet("public")]
        public async Task<ActionResult<List<PublicMeetingListItemDto>>> GetPublic(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetPublicMeetingsAsync(userId, ct));
        }

        [HttpGet("my/today")]
        public async Task<ActionResult<List<MeetingListItemDto>>> GetTodays(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetTodaysMeetingsAsync(userId, ct));
        }

        [HttpPost("{id:guid}/cancel")]
        public async Task<IActionResult> Cancel(Guid id, [FromBody] CancelMeetingRequest? req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.CancelMeetingAsync(id, userId, req?.Reason, ct);
            return NoContent();
        }

        [HttpPost("{id:guid}/leave")]
        public async Task<IActionResult> Leave(Guid id, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.LeaveMeetingAsync(id, userId, ct);
            return NoContent();
        }

        [HttpPost("check-conflict")]
        public async Task<ActionResult<CheckConflictResponse>> CheckConflict(
            [FromBody] CheckConflictRequest req,
            CancellationToken ct)
        {
            var userId = User.GetUserId();
            var duration = TimeSpan.FromMinutes(req.DurationMinutes);
            var conflicts = await _service.GetScheduleConflictsAsync(userId, req.StartsAt, duration, ct);

            return Ok(new CheckConflictResponse(
                conflicts.Count > 0,
                conflicts
            ));
        }

        [HttpGet("calendar")]
        public async Task<ActionResult<CalendarViewDto>> GetCalendar(
            [FromQuery] DateTimeOffset startDate,
            [FromQuery] DateTimeOffset endDate,
            CancellationToken ct)
        {
            var userId = User.GetUserId();

            if (endDate <= startDate)
                return BadRequest("End date must be after start date");

            if ((endDate - startDate).TotalDays > 90)
                return BadRequest("Date range cannot exceed 90 days");

            var calendar = await _service.GetCalendarViewAsync(userId, startDate, endDate, ct);
            return Ok(calendar);
        }

        [HttpGet("calendar/week")]
        public async Task<ActionResult<CalendarViewDto>> GetWeekCalendar(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var now = DateTimeOffset.UtcNow;

            var daysFromMonday = ((int)now.DayOfWeek - (int)DayOfWeek.Monday + 7) % 7;
            var startOfWeek = now.Date.AddDays(-daysFromMonday);
            var endOfWeek = startOfWeek.AddDays(7);

            var calendar = await _service.GetCalendarViewAsync(
                userId,
                new DateTimeOffset(startOfWeek, now.Offset),
                new DateTimeOffset(endOfWeek, now.Offset),
                ct);

            return Ok(calendar);
        }

        [HttpGet("calendar/month")]
        public async Task<ActionResult<CalendarViewDto>> GetMonthCalendar(
            [FromQuery] int? year,
            [FromQuery] int? month,
            CancellationToken ct)
        {
            var userId = User.GetUserId();
            var now = DateTimeOffset.UtcNow;

            var targetYear = year ?? now.Year;
            var targetMonth = month ?? now.Month;

            var startOfMonth = new DateTimeOffset(new DateTime(targetYear, targetMonth, 1), now.Offset);
            var endOfMonth = startOfMonth.AddMonths(1);

            var calendar = await _service.GetCalendarViewAsync(userId, startOfMonth, endOfMonth, ct);
            return Ok(calendar);
        }

        [HttpGet("{id:guid}")]
        public async Task<ActionResult<MeetingDetailsDto>> GetDetails(Guid id, CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetDetailsAsync(id, userId, ct));
        }

        [HttpPost]
        public async Task<ActionResult<Guid>> Create([FromBody] CreateMeetingRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            var id = await _service.CreateAsync(userId, req, ct);
            return Ok(id);
        }

        [HttpPut("{id:guid}")]
        public async Task<IActionResult> Update(Guid id, [FromBody] UpdateMeetingRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.UpdateAsync(id, userId, req, ct);
            return NoContent();
        }

        [HttpGet("my/past")]
        public async Task<ActionResult<List<MeetingListItemDto>>> GetMyPast(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetMyPastMeetingsAsync(userId, ct));
        }

        [HttpGet("{id:guid}/users")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetParticipants(Guid id, CancellationToken ct)
        {
            Guid userId = User.GetUserId();
            var participants = await _service.GetMeetingParticipantsAsync(id, userId, ct);
            return Ok(participants);
        }

        [HttpDelete("{id:guid}")]
        public async Task<IActionResult> Delete(Guid id, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.DeleteAsync(id, userId, ct);
            return NoContent();
        }

        [HttpPut("{id:guid}/image")]
        public async Task<IActionResult> UploadImage(Guid id, IFormFile image, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.UploadImageAsync(id, userId, image, ct);
            return NoContent();
        }

        [HttpPost("{id:guid}/invites")]
        public async Task<IActionResult> AddInvites(Guid id, [FromBody] AddMeetingInvitesRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.AddInvitesAsync(id, userId, req, ct);
            return NoContent();
        }
    }
}