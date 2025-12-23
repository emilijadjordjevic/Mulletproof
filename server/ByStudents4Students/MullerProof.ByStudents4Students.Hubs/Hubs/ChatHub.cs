using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using Microsoft.AspNetCore.SignalR;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Common.Registry;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Requests;
using MulletProof.ByStudents4Students.Application.DTOs.Chats.Response;
using MullerProof.ByStudents4Students.Hubs.Service;


namespace MullerProof.ByStudents4Students.Hubs.Hubs
{
    public class ChatHub : Hub<IChatClient>
    {
        private readonly IConnectionRegistry _registry;
        private readonly IUserContext _user;
        private readonly IChatService _chatService;
        private readonly IRealtimeNotifier _realtimeNotifier;

        public ChatHub(IConnectionRegistry registry, IUserContext user, IChatService chatService, IRealtimeNotifier notifier)
        {
            _registry = registry;
            _user = user;
            _chatService = chatService;
            _realtimeNotifier = notifier;
        }

        public override Task OnConnectedAsync()
        {
            _registry.Add(_user.UserId, Context.ConnectionId);
            return base.OnConnectedAsync();
        }

        public async override Task OnDisconnectedAsync(Exception? exception)
        {
            _registry.Remove(_user.UserId, Context.ConnectionId);
            await base.OnDisconnectedAsync(exception);
        }

        public async Task JoinChat(Guid chatId)
        {
            await _chatService.GetMessagesAsync(chatId, 1, 1);

            await Groups.AddToGroupAsync(Context.ConnectionId, SignalRNotifier.GroupName(chatId));
        }

        public Task LeaveChat(Guid chatId)
        {
            return Groups.RemoveFromGroupAsync(Context.ConnectionId, SignalRNotifier.GroupName(chatId));
        }

        public async Task<ChatMessageDto> SendMessage(Guid chatId, string content)
        {
            var dto = await _chatService.SendMessageAsync(new SendMessageRequest {ChatId = chatId, Content = content });
            return dto;
        }

        public async Task MarkRead(Guid chatId, DateTimeOffset readAt)
        {
            await _chatService.MarkChatReadAsync(new MarkChatReadRequest {ChatId = chatId, ReadAt = readAt });
        }
    }
}