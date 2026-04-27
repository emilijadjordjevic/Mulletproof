using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Chats;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Common.Helpers;
using System.Security.Claims;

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

        //[HttpGet("messages")]
        //public async Task<ActionResult> GetMessages(Guid meetingId, CancellationToken ct)
        //{
        //    var list = await _chatService.GetMessagesAsync(meetingId, ct);
        //    return Ok(list);
        //}

        //[HttpDelete("messages/{messageId:guid}")]
        //public async Task<IActionResult> DeleteMessage(Guid meetingId, Guid messageId, CancellationToken ct)
        //{
        //    var userId = User.GetUserId();
        //    await _chatService.DeleteMessageAsync(meetingId, messageId, userId, ct);
        //    return NoContent();
        //}

        //[HttpGet("members")]
        //public async Task<ActionResult> GetMembers(Guid meetingId, CancellationToken ct)
        //{
        //    var members = await _chatService.GetMembersAsync(meetingId, ct);
        //    return Ok(members);
        //}

        [HttpGet("{chatId:guid}/members")]
        public async Task<ActionResult<List<ChatMemberInfoDto>>> GetMembers(Guid chatId, CancellationToken ct)
        {
            var userId = User.GetUserId();
            return Ok(await _chatService.GetMembersAsync(chatId, userId, ct));
        }

        [HttpPut("{chatId:guid}/messages/{messageId:guid}")]
        public async Task<ActionResult<ChatMessageDto>> EditMessage(
            Guid chatId,
            Guid messageId,
            [FromBody] EditMessageRequest body,
            CancellationToken ct)
        {
            var userId = User.GetUserId();
            var dto = await _chatService.EditMessageAsync(chatId, messageId, userId, body.Content, ct);
            return Ok(dto);
        }


        [HttpDelete("{chatId:guid}/messages/{messageId:guid}")]
        public async Task<IActionResult> DeleteMessage(Guid chatId, Guid messageId, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _chatService.DeleteMessageAsync(chatId, messageId, userId, ct);
            return NoContent();
        }
    }
}
