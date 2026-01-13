using MulletProof.ByStudents4Students.Application.DTOs.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserRelationshipService
    {
        Task AddFriendAsync(Guid userId, Guid friendId);
        Task BlockUserAsync(Guid userId, Guid targetUserId);
        Task<IReadOnlyList<FriendDto>> GetFriendsAsync(Guid userId);
        Task<IReadOnlyList<UserProfileDto>> GetBlockedUsersAsync(Guid userId);
        Task SendFriendRequestAsync(Guid senderId, Guid receiverId);
        Task AcceptFriendRequestAsync(Guid receiverId, Guid senderId);
        Task RejectFriendRequestAsync(Guid receiverId, Guid senderId);
        Task UnblockUserAsync(Guid userId, Guid targetUserId);
        Task<IReadOnlyList<FriendRequestDto>> GetPendingFriendRequestsAsync(Guid userId);
        Task CancelFriendRequestAsync(Guid senderId, Guid receiverId);
    }
}
