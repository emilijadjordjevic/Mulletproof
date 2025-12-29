using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/invites")]
    public class ChatInvitesController : Controller
    {
        private readonly IChatService _chatService;

        public ChatInvitesController(IChatService chatService)
        {
            _chatService = chatService;
        }

        [HttpPost("chats/{chatId:guid}/invite")]
        public async Task<ActionResult<ChatInviteDto>> InviteToChat( [FromRoute] Guid chatId, [FromBody] InviteToChatRequest request)
        {
            var invite = await _chatService.InviteAsync(chatId, request);
            return Ok(invite);
        }

        [HttpPost("{inviteId:guid}/accept")]
        public async Task<IActionResult> AcceptInvite([FromRoute] Guid inviteId)
        {
            await _chatService.AcceptInviteAsync(inviteId);
            return NoContent();
        }

        [HttpPost("{inviteId:guid}/decline")]
        public async Task<IActionResult> DeclineInvite([FromRoute] Guid inviteId)
        {
            await _chatService.DeclineInviteAsync(inviteId);
            return NoContent();
        }
    }
}
