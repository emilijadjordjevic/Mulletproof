using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserRelationshipService : IUserRelationshipService
    {
        private readonly IUserRelationshipRepository _repository;

        public UserRelationshipService(IUserRelationshipRepository repository)
        {
            _repository = repository;
        }

        public async Task AddFriendAsync(Guid userId, Guid friendId)
        {
            if (userId == friendId)
                throw new InvalidOperationException("Cannot friend yourself.");

            var exists = await _repository.ExistsAsync(userId, friendId, UserRelationshipType.Friend);
            if (exists)
                return;

            var relationship = new UserRelationship
            {
                SourceUserId = userId,
                TargetUserId = friendId,
                Type = UserRelationshipType.Friend
            };

            await _repository.AddAsync(relationship);
        }

        public async Task BlockUserAsync(Guid userId, Guid targetUserId)
        {
            var friendship = await _repository.GetFriendshipAsync(userId, targetUserId);
            if (friendship != null)
            {
                await _repository.DeleteAsync(friendship);
            }

            var isBlocked = await _repository.ExistsAsync(
                userId,
                targetUserId,
                UserRelationshipType.Blocked);

            if (isBlocked)
                return;

            var relationship = new UserRelationship
            {
                SourceUserId = userId,
                TargetUserId = targetUserId,
                Type = UserRelationshipType.Blocked
            };

            await _repository.AddAsync(relationship);
        }

        public async Task<IReadOnlyList<FriendDto>> GetFriendsAsync(Guid userId)
        {
            var relationships = await _repository.GetFriendsAsync(userId);

            return relationships.Select(r =>
            {
                var friend = r.SourceUserId == userId
                    ? r.TargetUser
                    : r.SourceUser;

                return new FriendDto
                {
                    UserId = friend.Id,
                    Username = friend.Username,
                    ProfileImageUrl = friend.ProfileImageUrl
                };
            }).ToList();
        }

        //public async Task<IReadOnlyList<BlockedUserDto>> GetBlockedUsersAsync(Guid userId)
        //{
        //    var relationships = await _repository.GetBlockedUsersAsync(userId);

        //    return relationships.Select(r => new BlockedUserDto
        //    {
        //        UserId = r.TargetUser.Id,
        //        Username = r.TargetUser.Username
        //    }).ToList();
        //}

        public async Task SendFriendRequestAsync(Guid senderId, Guid receiverId)
        {
            if (senderId == receiverId)
                throw new InvalidOperationException("Cannot send request to yourself.");

            var isBlocked = await _repository.IsBlockedBetweenUsersAsync(senderId, receiverId);
            if (isBlocked)
                throw new InvalidOperationException("Cannot send friend request due to blocking.");

            var exists = await _repository.ExistsAsync(senderId, receiverId, UserRelationshipType.FriendRequest);
            if (exists) return;

            await _repository.AddAsync(new UserRelationship
            {
                SourceUserId = senderId,
                TargetUserId = receiverId,
                Type = UserRelationshipType.FriendRequest
            });
        }

        public async Task AcceptFriendRequestAsync(Guid receiverId, Guid senderId)
        {
            var request = await _repository.GetFriendRequestAsync(senderId, receiverId);
            if (request == null)
                throw new InvalidOperationException("Request not found.");

            await _repository.DeleteAsync(request);

            await _repository.AddAsync(new UserRelationship
            {
                SourceUserId = senderId,
                TargetUserId = receiverId,
                Type = UserRelationshipType.Friend
            });
        }

        public async Task RejectFriendRequestAsync(Guid receiverId, Guid senderId)
        {
            var request = await _repository.GetFriendRequestAsync(senderId, receiverId);
            if (request == null)
                return;

            await _repository.DeleteAsync(request);
        }

        public async Task UnblockUserAsync(Guid userId, Guid targetUserId)
        {
            var block = await _repository.GetBlockedRelationshipAsync(userId, targetUserId);
            if (block == null)
                return;

            await _repository.DeleteAsync(block);
        }

        public async Task<IReadOnlyList<FriendRequestDto>> GetPendingFriendRequestsAsync(Guid userId)
        {
            var requests = await _repository.GetPendingFriendRequestsAsync(userId);

            return requests.Select(r => new FriendRequestDto
            {
                SenderId = r.SourceUser.Id,
                Username = r.SourceUser.Username,
                ProfileImageUrl = r.SourceUser.ProfileImageUrl,
                SentAt = r.CreatedAt
            }).ToList();
        }

        public async Task CancelFriendRequestAsync(Guid senderId, Guid receiverId)
        {
            var request = await _repository.GetFriendRequestAsync(senderId, receiverId);
            if (request == null)
                return;

            await _repository.DeleteAsync(request);
        }

        public async Task<IReadOnlyList<UserProfileDto>> GetBlockedUsersAsync(Guid userId)
        {
            var relationships = await _repository.GetBlockedUsersAsync(userId);

            return relationships.Select(r =>
            {
                var u = r.TargetUser;

                return new UserProfileDto
                {
                    Id = u.Id,
                    FirstName = u.FirstName,
                    LastName = u.LastName,
                    ProfileImageUrl = u.ProfileImageUrl,
                    Gender = u.Gender,
                    City = u.City,

                    UniversityId = u.UniversityId,
                    UniversityName = u.University?.Name,

                    FacultyId = u.FacultyId,
                    FacultyName = u.Faculty?.Name,

                    StudyProgramId = u.StudyProgramId,
                    StudyProgramName = u.StudyProgram?.Name,

                    StudyYearId = u.StudyYearId,
                    StudyYearCode = u.StudyYear?.Code,

                    Status = u.Status
                };
            }).ToList();
        }

    }
}
