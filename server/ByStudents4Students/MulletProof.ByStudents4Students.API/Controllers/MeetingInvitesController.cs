using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/meetings")]
    public class MeetingInvitesController : Controller
    {
        private readonly IMeetingInviteService _invites;

        public MeetingInvitesController(IMeetingInviteService invites) => _invites = invites;

        [HttpPost("{meetingId:guid}/invites")]
        public async Task<ActionResult<MeetingInviteDto>> Invite(Guid meetingId, [FromBody] InviteToMeetingRequest req, CancellationToken ct)
        {
            var dto = await _invites.InviteAsync(meetingId, req, ct);
            return Ok(dto);
        }

        [HttpPost("invites/{inviteId:guid}/accept")]
        public async Task<IActionResult> Accept(Guid inviteId, CancellationToken ct)
        {
            await _invites.AcceptAsync(inviteId, ct);
            return NoContent();
        }

        [HttpPost("invites/{inviteId:guid}/decline")]
        public async Task<IActionResult> Decline(Guid inviteId, CancellationToken ct)
        {
            await _invites.DeclineAsync(inviteId, ct);
            return NoContent();
        }
    }
}