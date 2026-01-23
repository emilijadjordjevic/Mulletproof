using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using System.Security.Claims;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/meetings")]
    public class MeetingJoinRequestsController : ControllerBase
    {
        private readonly IMeetingJoinRequestService _svc;
        public MeetingJoinRequestsController(IMeetingJoinRequestService svc) => _svc = svc;

        [HttpPost("{meetingId:guid}/join-requests")]
        public async Task<ActionResult<Guid>> RequestJoin(Guid meetingId, [FromBody] string? message, CancellationToken ct)
        {
            //var nameId = User.FindFirstValue(ClaimTypes.NameIdentifier);
            //var sub = User.FindFirstValue("sub");
            //return BadRequest($"NameId={nameId ?? "null"} sub={sub ?? "null"}");

            var id = await _svc.RequestJoinAsync(meetingId, message, CancellationToken.None);
            return Ok(id);
        }

        [HttpGet("{meetingId:guid}/join-requests/pending")]
        public async Task<ActionResult> GetPending(Guid meetingId, CancellationToken ct)
        {
            var list = await _svc.GetPendingAsync(meetingId, ct);
            return Ok(list);
        }

        [HttpPost("join-requests/{requestId:guid}/approve")]
        public async Task<IActionResult> Approve(Guid requestId, CancellationToken ct)
        {
            await _svc.ApproveAsync(requestId, ct);
            return NoContent();
        }

        [HttpPost("join-requests/{requestId:guid}/decline")]
        public async Task<IActionResult> Decline(Guid requestId, CancellationToken ct)
        {
            await _svc.DeclineAsync(requestId, ct);
            return NoContent();
        }
    }
}
