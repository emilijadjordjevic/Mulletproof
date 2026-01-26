using FirebaseAdmin.Messaging;
using Microsoft.Extensions.Logging;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;

namespace MulletProof.ByStudents4Students.Application.Services.Notifications
{
    public class FcmPushNotificationService : IFcmPushNotificationsService
    {
        private readonly IFcmTokenRepository _tokenRepo;
        private readonly ILogger<FcmPushNotificationService> _logger;

        public FcmPushNotificationService(
            IFcmTokenRepository tokenRepo,
            ILogger<FcmPushNotificationService> logger)
        {
            _tokenRepo = tokenRepo;
            _logger = logger;
        }

        public async Task SendNotificationAsync(Guid userId, NotificationDto notification, CancellationToken ct)
        {
            try
            {
                var tokens = await _tokenRepo.GetActiveTokensForUserAsync(userId, ct);

                if (tokens.Count == 0)
                {
                    _logger.LogDebug("No FCM tokens found for user {UserId}", userId);
                    return;
                }

                var channelId = notification.Type == NotificationType.ChatMessage
                    ? "chat_notifications"
                    : "meeting_notifications";

                var data = BuildNotificationData(notification);
                var message = new MulticastMessage
                {
                    Tokens = tokens,
                    Notification = new Notification
                    {
                        Title = notification.Title,
                        Body = notification.Body
                    },
                    Data = data,
                    Android = new AndroidConfig
                    {
                        Priority = Priority.High,
                        Notification = new AndroidNotification
                        {
                            ChannelId = channelId,
                            Priority = NotificationPriority.HIGH,
                            DefaultSound = true,
                            DefaultVibrateTimings = true
                        }
                    },
                    Apns = new ApnsConfig
                    {
                        Aps = new Aps
                        {
                            Alert = new ApsAlert
                            {
                                Title = notification.Title,
                                Body = notification.Body
                            },
                            Sound = "default",
                            Badge = 1
                        }
                    }
                };

                var response = await FirebaseMessaging.DefaultInstance.SendEachForMulticastAsync(message, ct);

                _logger.LogInformation(
                    "FCM sent to user {UserId}: {SuccessCount} success, {FailureCount} failures",
                    userId, response.SuccessCount, response.FailureCount);

                await HandleFailedTokensAsync(response, tokens, ct);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Failed to send FCM notification to user {UserId}", userId);
            }
        }

        public async Task SendBulkNotificationsAsync(IEnumerable<Guid> userIds, NotificationDto notification, CancellationToken ct)
        {
            var tasks = userIds.Select(userId => SendNotificationAsync(userId, notification, ct));
            await Task.WhenAll(tasks);
        }

        private Dictionary<string, string> BuildNotificationData(NotificationDto notification)
        {
            var data = new Dictionary<string, string>
            {
                ["notificationId"] = notification.Id.ToString(),
                ["type"] = notification.Type.ToString(),
                ["title"] = notification.Title,
                ["body"] = notification.Body,
                ["isRead"] = notification.IsRead.ToString().ToLower(),
                ["createdAt"] = notification.CreatedAt.ToString("o")
            };

            if (notification.MeetingId != null)
                data["meetingId"] = notification.MeetingId.ToString();

            if (notification.MeetingInviteId != null)
                data["meetingInviteId"] = notification.MeetingInviteId.ToString();

            if (notification.ChatId != null)
                data["chatId"] = notification.ChatId.ToString();

            if (notification.ChatMessageId != null)
                data["chatMessageId"] = notification.ChatMessageId.ToString();

            return data;
        }

        private async Task HandleFailedTokensAsync(BatchResponse response, List<string> tokens, CancellationToken ct)
        {
            if (response.FailureCount == 0) return;

            var tokensToDeactivate = new List<string>();

            for (int i = 0; i < response.Responses.Count; i++)
            {
                var resp = response.Responses[i];
                if (!resp.IsSuccess)
                {
                    var errorCode = resp.Exception?.MessagingErrorCode;

                    if (errorCode == MessagingErrorCode.Unregistered ||
                        errorCode == MessagingErrorCode.InvalidArgument)
                    {
                        tokensToDeactivate.Add(tokens[i]);
                        _logger.LogWarning("Deactivating invalid FCM token: {Token}", tokens[i].Substring(0, 10) + "...");
                    }
                }
            }

            foreach (var token in tokensToDeactivate)
            {
                await _tokenRepo.DeactivateTokenAsync(token, ct);
            }

            if (tokensToDeactivate.Count > 0)
            {
                await _tokenRepo.SaveChangesAsync(ct);
            }
        }
    }
}