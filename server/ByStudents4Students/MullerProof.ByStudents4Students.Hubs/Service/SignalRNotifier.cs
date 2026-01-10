using Microsoft.AspNetCore.SignalR;
using MullerProof.ByStudents4Students.Hubs.Hubs;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MulletProof.ByStudents4Students.Application.DTOs.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Common.Registry;

namespace MullerProof.ByStudents4Students.Hubs.Service
{
    public class SignalRNotifier : IRealtimeNotifier
    {
        private readonly IHubContext<ChatHub, IChatClient> _hub;
        private readonly IConnectionRegistry _registry;

        public SignalRNotifier(IHubContext<ChatHub, IChatClient> hub, IConnectionRegistry registry)
        {
            _hub = hub;
            _registry = registry;
        }

        public async Task NotifyChatInviteAsync(Guid invitedUserId, ChatInviteDto invite, CancellationToken ct = default)
        {
            foreach (var conn in _registry.GetConnections(invitedUserId))
                await _hub.Clients.Client(conn).ChatInviteReceived(invite);
        }

        public async Task NotifyChatMessageAsync(Guid chatId, ChatMessageDto message, IEnumerable<Guid> recipientUserIds, CancellationToken ct = default)
        {
            foreach (var userId in recipientUserIds.Distinct())
            {
                foreach (var conn in _registry.GetConnections(userId))
                    await _hub.Clients.Client(conn).ChatMessageReceived(message);
            }
        }

        public static string GroupName(Guid chatId) => $"chat:{chatId}";

        public async Task NotifyNotificationAsync(Guid userId, NotificationDto notif, CancellationToken ct = default)
        {
            foreach (var conn in _registry.GetConnections(userId))
                await _hub.Clients.Client(conn).NotificationReceived(notif);
        }
    }
}