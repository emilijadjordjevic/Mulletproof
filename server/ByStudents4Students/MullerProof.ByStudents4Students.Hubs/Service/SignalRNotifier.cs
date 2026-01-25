using Microsoft.AspNetCore.SignalR;
using Microsoft.Extensions.Logging;
using MullerProof.ByStudents4Students.Hubs.Hubs;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;
using MulletProof.ByStudents4Students.Common.Registry;

namespace MullerProof.ByStudents4Students.Hubs.Service
{
    public class SignalRNotifier : IRealtimeNotifier
    {
        private readonly IHubContext<ChatHub, IChatClient> _hub;
        private readonly IConnectionRegistry _registry;
        private readonly IFcmPushNotificationsService _fcmService;
        private readonly ILogger<SignalRNotifier> _logger;

        public SignalRNotifier(
            IHubContext<ChatHub, IChatClient> hub,
            IConnectionRegistry registry,
            IFcmPushNotificationsService fcmService,
            ILogger<SignalRNotifier> logger)
        {
            _hub = hub;
            _registry = registry;
            _fcmService = fcmService;
            _logger = logger;
        }

        public async Task NotifyChatInviteAsync(Guid invitedUserId, ChatInviteDto invite, CancellationToken ct = default)
        {
            var connections = _registry.GetConnections(invitedUserId).ToList();

            if (connections.Any())
            {
                foreach (var conn in connections)
                {
                    try
                    {
                        await _hub.Clients.Client(conn).ChatInviteReceived(invite);
                    }
                    catch (Exception ex)
                    {
                        _logger.LogWarning(ex, "Failed to send chat invite via SignalR to connection {ConnectionId}", conn);
                    }
                }
            }
        }

        public async Task NotifyChatMessageAsync(
            Guid chatId,
            ChatMessageDto message,
            IEnumerable<Guid> recipientUserIds,
            CancellationToken ct = default)
        {
            foreach (var userId in recipientUserIds.Distinct())
            {
                var connections = _registry.GetConnections(userId).ToList();

                if (connections.Any())
                {
                    foreach (var conn in connections)
                    {
                        try
                        {
                            await _hub.Clients.Client(conn).ChatMessageReceived(message);
                        }
                        catch (Exception ex)
                        {
                            _logger.LogWarning(ex, "Failed to send chat message via SignalR to user {UserId}", userId);
                        }
                    }
                }
            }
        }

        public static string GroupName(Guid chatId) => $"chat:{chatId}";

        public async Task NotifyNotificationAsync(Guid userId, NotificationDto notif, CancellationToken ct = default)
        {
            var connections = _registry.GetConnections(userId).ToList();
            var isUserOnline = connections.Any();

            if (isUserOnline)
            {
                foreach (var conn in connections)
                {
                    try
                    {
                        await _hub.Clients.Client(conn).NotificationReceived(notif);
                    }
                    catch (Exception ex)
                    {
                        _logger.LogWarning(ex, "Failed to send notification via SignalR to connection {ConnectionId}", conn);
                    }
                }
            }

            try
            {
                await _fcmService.SendNotificationAsync(userId, notif, ct);
                _logger.LogDebug("Push notification sent to user {UserId} (Online: {IsOnline})", userId, isUserOnline);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "Failed to send push notification to user {UserId}", userId);
            }
        }

        public async Task NotifyChatMessageDeletedAsync(Guid chatId, ChatMessageDeletedDto dto, CancellationToken ct = default)
        {
            await _hub.Clients.Group(GroupName(chatId)).ChatMessageDeleted(dto);
        }
    }
}