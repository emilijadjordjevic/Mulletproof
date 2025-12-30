using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    public class NotificationController : Controller
    {
        [ApiController]
        [Authorize(Roles = "Admin")]
        [Route("api/admin/notifications")]
        public class AdminNotificationController : ControllerBase
        {
            private readonly INotificationService _notificationService;
            private readonly IRealtimeNotificationService _realtimeNotificationService;

            public AdminNotificationController(
                INotificationService notificationService,
                IRealtimeNotificationService realtimeNotificationService)
            {
                _notificationService = notificationService;
                _realtimeNotificationService = realtimeNotificationService;
            }

            [HttpPost("send")]
            [ProducesResponseType(StatusCodes.Status200OK)]
            [ProducesResponseType(StatusCodes.Status400BadRequest)]
            public async Task<IActionResult> SendNotification([FromBody] SendNotificationRequest request)
            {
                if (request.UserId == Guid.Empty)
                    return BadRequest("UserId is required");

                if (string.IsNullOrWhiteSpace(request.Title))
                    return BadRequest("Title is required");

                if (string.IsNullOrWhiteSpace(request.Body))
                    return BadRequest("Body is required");

                await _notificationService.CreateNotificationAsync(new CreateNotificationDto
                {
                    UserId = request.UserId,
                    Type = request.Type,
                    Title = request.Title,
                    Body = request.Body,
                    ActionUrl = request.ActionUrl,
                    ChatId = request.ChatId,
                    EventId = request.EventId,
                    MessageId = request.MessageId,
                    InviteId = request.InviteId,
                    ExpiresAt = request.ExpiresAt
                });

                return Ok(new { message = "Notification sent successfully" });
            }

            [HttpPost("send-batch")]
            [ProducesResponseType(StatusCodes.Status200OK)]
            [ProducesResponseType(StatusCodes.Status400BadRequest)]
            public async Task<IActionResult> SendBatchNotifications([FromBody] SendBatchNotificationRequest request)
            {
                if (request.UserIds == null || !request.UserIds.Any())
                    return BadRequest("UserIds cannot be empty");

                if (string.IsNullOrWhiteSpace(request.Title))
                    return BadRequest("Title is required");

                if (string.IsNullOrWhiteSpace(request.Body))
                    return BadRequest("Body is required");

                var notifications = request.UserIds.Select(userId => new CreateNotificationDto
                {
                    UserId = userId,
                    Type = request.Type,
                    Title = request.Title,
                    Body = request.Body,
                    ActionUrl = request.ActionUrl,
                    EventId = request.EventId,
                    ExpiresAt = request.ExpiresAt
                }).ToList();

                await _notificationService.CreateNotificationsAsync(notifications);

                return Ok(new { message = $"Notifications sent to {request.UserIds.Count} users" });
            }

            [HttpPost("broadcast-ephemeral")]
            [ProducesResponseType(StatusCodes.Status200OK)]
            [ProducesResponseType(StatusCodes.Status400BadRequest)]
            public async Task<IActionResult> BroadcastEphemeralNotification([FromBody] BroadcastEphemeralRequest request)
            {
                if (string.IsNullOrWhiteSpace(request.Title))
                    return BadRequest("Title is required");

                if (string.IsNullOrWhiteSpace(request.Body))
                    return BadRequest("Body is required");

                var ephemeralNotif = new EphemeralNotificationDto
                {
                    Type = request.Type,
                    Title = request.Title,
                    Body = request.Body,
                    ActionUrl = request.ActionUrl,
                    EventId = request.EventId,
                    CreatedAt = DateTime.UtcNow
                };

                await _realtimeNotificationService.BroadcastEphemeralNotificationAsync(ephemeralNotif);

                return Ok(new { message = "Ephemeral notification broadcasted to all online users" });
            }

            [HttpPost("send-ephemeral")]
            [ProducesResponseType(StatusCodes.Status200OK)]
            [ProducesResponseType(StatusCodes.Status400BadRequest)]
            public async Task<IActionResult> SendEphemeralNotification([FromBody] SendEphemeralRequest request)
            {
                if (request.UserIds == null || !request.UserIds.Any())
                    return BadRequest("UserIds cannot be empty");

                if (string.IsNullOrWhiteSpace(request.Title))
                    return BadRequest("Title is required");

                if (string.IsNullOrWhiteSpace(request.Body))
                    return BadRequest("Body is required");

                var ephemeralNotif = new EphemeralNotificationDto
                {
                    Type = request.Type,
                    Title = request.Title,
                    Body = request.Body,
                    ActionUrl = request.ActionUrl,
                    EventId = request.EventId,
                    CreatedAt = DateTime.UtcNow
                };

                await _realtimeNotificationService.SendEphemeralNotificationAsync(request.UserIds, ephemeralNotif);

                return Ok(new { message = $"Ephemeral notification sent to {request.UserIds.Count} users" });
            }

            [HttpPost("system-announcement")]
            [ProducesResponseType(StatusCodes.Status200OK)]
            [ProducesResponseType(StatusCodes.Status400BadRequest)]
            public async Task<IActionResult> SendSystemAnnouncement([FromBody] SystemAnnouncementRequest request)
            {
                if (string.IsNullOrWhiteSpace(request.Title))
                    return BadRequest("Title is required");

                if (string.IsNullOrWhiteSpace(request.Body))
                    return BadRequest("Body is required");

                if (request.TargetUserIds == null || !request.TargetUserIds.Any())
                    return BadRequest("TargetUserIds cannot be empty");

                var notifications = request.TargetUserIds.Select(userId => new CreateNotificationDto
                {
                    UserId = userId,
                    Type = (int)NotificationType.SystemAnnouncement,
                    Title = request.Title,
                    Body = request.Body,
                    ActionUrl = request.ActionUrl,
                    ExpiresAt = request.ExpiresAt
                }).ToList();

                await _notificationService.CreateNotificationsAsync(notifications);

                return Ok(new { message = $"System announcement sent to {request.TargetUserIds.Count} users" });
            }
        }
    }
}
