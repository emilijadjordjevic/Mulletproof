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
using MulletProof.ByStudents4Students.Application.DTOs.Chats;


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
                await _users.SetPresenceAsync(_user.UserId, true, Context.ConnectionAborted);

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

        public Task<ChatMessageDto> SendMessage(Guid chatId, string content)
        {
            return _chatService.SendMessageAsync(new SendMessageRequest
            {
                ChatId = chatId,
                Content = content
            });
        }

        //public async Task MarkRead(Guid chatId, DateTimeOffset readAt)
        //{
        //    var serverReadAt = readAt == default ? DateTimeOffset.UtcNow : readAt;

        //    await _chatService.MarkChatReadAsync(new MarkChatReadRequest
        //    {
        //        ChatId = chatId,
        //        ReadAt = serverReadAt
        //    });

        //    await _realtimeNotifier.NotifyChatReadReceiptAsync(chatId, new ChatReadReceiptDto(
        //        ChatId: chatId,
        //        UserId: _user.UserId,
        //        ReadAt: serverReadAt
        //    ));
        //}

        public async Task MarkRead(Guid chatId, string? readAtIso)
        {
            DateTimeOffset serverReadAt;

            if (!string.IsNullOrWhiteSpace(readAtIso) &&
                DateTimeOffset.TryParse(readAtIso, null, System.Globalization.DateTimeStyles.RoundtripKind, out var parsed))
                serverReadAt = parsed;
            else
                serverReadAt = DateTimeOffset.UtcNow;

            await _chatService.MarkChatReadAsync(new MarkChatReadRequest
            {
                ChatId = chatId,
                ReadAt = serverReadAt
            });

            await _realtimeNotifier.NotifyChatReadReceiptAsync(chatId, new ChatReadReceiptDto(
                ChatId: chatId,
                UserId: _user.UserId,
                ReadAt: serverReadAt
            ));
        }

        public Task SetPresence(bool isOnline)
        {
            return _users.SetPresenceAsync(_user.UserId, isOnline, CancellationToken.None);
        }

        public async Task Typing(Guid chatId, bool isTyping)
        {
            await _chatService.GetMessagesAsync(chatId, 1, 1);

            await _realtimeNotifier.NotifyChatTypingAsync(chatId, new ChatTypingDto(
                ChatId: chatId,
                UserId: _user.UserId,
                IsTyping: isTyping,
                At: DateTimeOffset.UtcNow
            ));
        }

        public Task<ChatMessageDto> EditMessage(Guid chatId, Guid messageId, string content)
        {
            return _chatService.EditMessageAsync(chatId, messageId, _user.UserId, content, Context.ConnectionAborted);
        }
    }
}