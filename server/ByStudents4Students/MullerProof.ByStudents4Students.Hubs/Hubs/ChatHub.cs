using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using Microsoft.AspNetCore.SignalR;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Common.Registry;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MullerProof.ByStudents4Students.Hubs.Service;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.DTOs.User;


namespace MullerProof.ByStudents4Students.Hubs.Hubs
{
    public class ChatHub : Hub<IChatClient>
    {
        private readonly IConnectionRegistry _registry;
        private readonly IUserContext _user;
        private readonly IChatService _chatService;
        private readonly IRealtimeNotifier _realtimeNotifier;
        private readonly IUserService _users;

        public ChatHub(IConnectionRegistry registry, IUserContext user, IChatService chatService, IRealtimeNotifier notifier, IUserService userService)
        {
            _registry = registry;
            _user = user;
            _chatService = chatService;
            _realtimeNotifier = notifier;
            _users = userService;
        }

        public override async Task OnConnectedAsync()
        {
            var isFirst = _registry.Add(_user.UserId, Context.ConnectionId);

            if (isFirst)
            {
                await _users.SetPresenceAsync(_user.UserId, true, Context.ConnectionAborted);
            }

            await base.OnConnectedAsync();
        }

        public override async Task OnDisconnectedAsync(Exception? exception)
        {
            var isLast = _registry.Remove(_user.UserId, Context.ConnectionId, out var lastChats);

            if (isLast)
            {
                await _users.SetPresenceAsync(_user.UserId, false, CancellationToken.None);

                var now = DateTimeOffset.UtcNow;

                foreach (var chatId in lastChats.Distinct())
                {
                    await _realtimeNotifier.NotifyPresenceChangedAsync(chatId, new PresenceChangedDto
                    {
                        ChatId = chatId,
                        UserId = _user.UserId,
                        IsOnline = false,
                        PresenceUpdatedAt = now,
                        LastSeenAt = now
                    });
                }
            }

            await base.OnDisconnectedAsync(exception);
        }

        public async Task JoinChat(Guid chatId)
        {
            await _chatService.GetMessagesAsync(chatId, 1, 1);

            await Groups.AddToGroupAsync(Context.ConnectionId, SignalRNotifier.GroupName(chatId));
            _registry.JoinChat(_user.UserId, Context.ConnectionId, chatId);

            var now = DateTimeOffset.UtcNow;
            await _realtimeNotifier.NotifyPresenceChangedAsync(chatId, new PresenceChangedDto
            {
                ChatId = chatId,
                UserId = _user.UserId,
                IsOnline = true,
                PresenceUpdatedAt = now,
                LastSeenAt = null
            });
        }

        public async Task LeaveChat(Guid chatId)
        {
            await Groups.RemoveFromGroupAsync(Context.ConnectionId, SignalRNotifier.GroupName(chatId));
            _registry.LeaveChat(_user.UserId, Context.ConnectionId, chatId);
        }

        public async Task<ChatMessageDto> SendMessage(Guid chatId, string content)
        {
            return await _chatService.SendMessageAsync(new SendMessageRequest
            {
                ChatId = chatId,
                Content = content
            });
        }

        public async Task MarkRead(Guid chatId, DateTimeOffset readAt)
        {
            await _chatService.MarkChatReadAsync(new MarkChatReadRequest
            {
                ChatId = chatId,
                ReadAt = readAt
            });
        }

        public async Task SetPresence(bool isOnline)
        {
            await _users.SetPresenceAsync(_user.UserId, isOnline, CancellationToken.None);
        }
    }
}