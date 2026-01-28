using Microsoft.AspNetCore.SignalR;
using Microsoft.Extensions.Logging;
using MullerProof.ByStudents4Students.Hubs.Hubs;
using MulletProof.ByStudents4Students.Application.DTOs.Chats;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.DTOs.User;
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
            var delivered = false;

            foreach (var connId in connections)
            {
                try
                {
                    await _hub.Clients.Client(connId).NotificationReceived(notif);
                    delivered = true;
                }
                catch (Exception ex)
                {
                    _logger.LogWarning(ex, "SignalR notify failed userId={UserId} connId={ConnId}", userId, connId);
                }
            }

            if (delivered) return;

            try
            {
                await _fcmService.SendNotificationAsync(userId, notif, ct);
                _logger.LogInformation("FCM fallback sent userId={UserId} notifId={NotifId}", userId, notif.Id);
            }
            catch (Exception ex)
            {
                _logger.LogError(ex, "FCM send failed userId={UserId} notifId={NotifId}", userId, notif.Id);
            }
        }

        public async Task NotifyChatMessageDeletedAsync(Guid chatId, ChatMessageDeletedDto dto, CancellationToken ct = default)
        {
            await _hub.Clients.Group(GroupName(chatId)).ChatMessageDeleted(dto);
        }

        public async Task NotifyPresenceChangedAsync(Guid chatId, PresenceChangedDto dto, CancellationToken ct = default)
        {
            await _hub.Clients.Group(GroupName(chatId)).PresenceChanged(dto);
        }

        public Task NotifyChatTypingAsync(Guid chatId, ChatTypingDto dto, CancellationToken ct = default)
            => _hub.Clients.Group(GroupName(chatId)).ChatTyping(dto);

        public Task NotifyChatReadReceiptAsync(Guid chatId, ChatReadReceiptDto dto, CancellationToken ct = default)
            => _hub.Clients.Group(GroupName(chatId)).ChatReadReceipt(dto);

        public Task NotifyChatMessageEditedAsync(Guid chatId, ChatMessageDto dto, CancellationToken ct = default)
            => _hub.Clients.Group(GroupName(chatId)).ChatMessageEdited(dto);

    }
}