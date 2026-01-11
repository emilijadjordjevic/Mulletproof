using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserRelationshipRepository
    {
        Task AddAsync(UserRelationship relationship);
        Task<bool> ExistsAsync(Guid sourceUserId, Guid targetUserId, UserRelationshipType type);
        Task<List<UserRelationship>> GetFriendsAsync(Guid userId);
        Task<List<UserRelationship>> GetBlockedUsersAsync(Guid userId);
        Task<UserRelationship?> GetFriendRequestAsync(Guid senderId, Guid receiverId);
        Task DeleteAsync(UserRelationship relationship);
        Task<UserRelationship?> GetBlockedRelationshipAsync(Guid userId, Guid targetUserId);
        Task<IEnumerable<User>> GetUsersWithDetailsAsync();
        Task<List<Guid>> GetExcludedUserIdsAsync(Guid userId);
        Task<List<UserRelationship>> GetPendingFriendRequestsAsync(Guid userId);
        Task<bool> IsBlockedBetweenUsersAsync(Guid userId1, Guid userId2);
        Task<UserRelationship?> GetFriendshipAsync(Guid userId1, Guid userId2);
    }
}
