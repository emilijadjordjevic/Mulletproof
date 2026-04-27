using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/notifications")]
    public class NotificationsController : ControllerBase
    {
        private readonly INotificationService _service;
        private readonly IFcmTokenRepository _fcmTokenRepo;
        private readonly IUserContext _user;

        public NotificationsController(INotificationService service, IFcmTokenRepository fcmTokenRepo, IUserContext user)
        {
            _service = service;
            _fcmTokenRepo = fcmTokenRepo;
            _user = user;
        }

        [HttpDelete("{id:guid}")]
        public async Task<IActionResult> Delete(Guid id, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.DeleteAsync(userId, id, ct);
            return NoContent();
        }

        [HttpDelete("batch")]
        public async Task<IActionResult> DeleteBatch([FromBody] DeleteNotificationsRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _service.DeleteBatchAsync(userId, req?.Ids ?? new List<Guid>(), ct);
            return NoContent();
        }

        [HttpDelete("read")]
        public async Task<IActionResult> DeleteAllRead(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var deleted = await _service.DeleteAllReadAsync(userId, ct);
            return Ok(new { deleted });
        }

        [HttpDelete("all")]
        public async Task<IActionResult> DeleteAll(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var deleted = await _service.DeleteAllAsync(userId, ct);
            return Ok(new { deleted });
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

        [HttpPost("register-fcm-token")]
        public async Task<IActionResult> RegisterFcmToken(
            [FromBody] RegisterFcmTokenRequest req,
            CancellationToken ct)
        {
            if (string.IsNullOrWhiteSpace(req.Token))
                return BadRequest(new { error = "Token is required" });

            await _fcmTokenRepo.UpsertTokenAsync(_user.UserId, req.Token, ct);
            await _fcmTokenRepo.SaveChangesAsync(ct);

            return Ok(new { message = "FCM token registered successfully" });
        }

        [HttpDelete("unregister-fcm-token")]
        public async Task<IActionResult> UnregisterFcmToken(CancellationToken ct)
        {
            var token = Request.Headers["X-FCM-Token"].FirstOrDefault();

            if (string.IsNullOrWhiteSpace(token))
                return BadRequest(new { error = "Token is required in X-FCM-Token header" });

            await _fcmTokenRepo.DeactivateTokenAsync(token, ct);
            await _fcmTokenRepo.SaveChangesAsync(ct);

            return Ok(new { message = "FCM token unregistered successfully" });
        }

        [HttpGet("unread-count")]
        public async Task<ActionResult<object>> GetUnreadCount(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var count = await _service.GetUnreadCountAsync(userId, ct);
            return Ok(new { count, hasUnread = count > 0 });
        }
    }
}