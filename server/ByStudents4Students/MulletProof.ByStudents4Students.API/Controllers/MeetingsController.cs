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

        [HttpGet("my/past")]
        public async Task<ActionResult<List<MeetingListItemDto>>> GetMyPast(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetMyMeetingsPastAsync(userId, ct));
        }

        [HttpGet("public")]
        public async Task<ActionResult<List<PublicMeetingListItemDto>>> GetPublic(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetPublicMeetingsAsync(userId, ct));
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

        [HttpGet("public")]
        public async Task<ActionResult<List<PublicMeetingListItemDto>>> GetPublic(CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _service.GetPublicMeetingsAsync(userId, ct));
        }

        [HttpGet("{id:guid}/users")]
        public async Task<ActionResult<List<MeetingParticipantDto>>> GetParticipants(Guid id, CancellationToken ct)
        {
            Guid userId = User.GetUserId(); // Vraća Guid, nema više greške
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