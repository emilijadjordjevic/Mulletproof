using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/chats")]
    public class ChatController : Controller
    {
        private readonly IChatService _chatService;

        public ChatController(IChatService chatService)
        {
            _chatService = chatService;
        }

        [HttpGet("{chatId:guid}/messages")]
        public async Task<ActionResult<List<ChatMessageDto>>> GetMessages(
            [FromRoute] Guid chatId,
            [FromQuery] int page = 1,
            [FromQuery] int batchSize = 50)
        {
            var messages = await _chatService.GetMessagesAsync(chatId, page, batchSize);
            return Ok(messages);
        }

        [HttpPost("{chatId:guid}/messages")]
        public async Task<ActionResult<ChatMessageDto>> SendMessage(
            [FromRoute] Guid chatId,
            [FromBody] SendMessageRequest body)
        {
            var dto = await _chatService.SendMessageAsync(
                new SendMessageRequest { ChatId = chatId, Content = body.Content });

            return StatusCode(StatusCodes.Status201Created, dto);
        }

        [HttpPost("{chatId:guid}/read")]
        public async Task<IActionResult> MarkRead(Guid chatId, [FromBody] MarkChatReadRequest req, CancellationToken ct)
        {
            req.ChatId = chatId;
            await _chatService.MarkChatReadAsync(req, ct);
            return NoContent();
        }
    }
}
