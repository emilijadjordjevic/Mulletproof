using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    public class NotificationController : Controller
    {
        [ApiController]
        [Authorize]
        [Route("api/notifications")]
        public class NotificationsController : ControllerBase
        {
            private readonly INotificationService _service;

            public NotificationsController(INotificationService service)
            {
                _service = service;
            }

            [HttpGet("my")]
            public async Task<ActionResult<List<NotificationDto>>> GetMy(
                [FromQuery] int page = 1,
                [FromQuery] int batchSize = 50,
                CancellationToken ct = default)
            {
                var userId = User.GetUserId();
                return Ok(await _service.GetMyAsync(userId, page, batchSize, ct));
            }

            [HttpPost("{id:guid}/read")]
            public async Task<IActionResult> MarkRead(Guid id, CancellationToken ct)
            {
                var userId = User.GetUserId();
                await _service.MarkReadAsync(userId, id, ct);
                return NoContent();
            }
        }
    }
}
