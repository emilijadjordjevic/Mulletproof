using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserRelationshipRepository : IUserRelationshipRepository
    {
        private readonly ApplicationDbContext _context;

        public UserRelationshipRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task AddAsync(UserRelationship relationship)
        {
            _context.UserRelationships.Add(relationship);
            await _context.SaveChangesAsync();
        }

        public async Task<bool> ExistsAsync(Guid sourceUserId, Guid targetUserId, UserRelationshipType type)
        {
            return await _context.UserRelationships.AnyAsync(r =>
                r.SourceUserId == sourceUserId &&
                r.TargetUserId == targetUserId &&
                r.Type == type);
        }

        public async Task<List<UserRelationship>> GetFriendsAsync(Guid userId)
        {
            return await _context.UserRelationships
                .Include(r => r.SourceUser)
                .Include(r => r.TargetUser)
                .Where(r =>
                    r.Type == UserRelationshipType.Friend &&
                    (r.SourceUserId == userId || r.TargetUserId == userId))
                .ToListAsync();
        }

        //public async Task<List<UserRelationship>> GetBlockedUsersAsync(Guid userId)
        //{
        //    return await _context.UserRelationships
        //        .Include(r => r.TargetUser)
        //        .Where(r =>
        //            r.Type == UserRelationshipType.Blocked &&
        //            r.SourceUserId == userId)
        //        .ToListAsync();
        //}

        public async Task<List<UserRelationship>> GetBlockedUsersAsync(Guid userId)
        {
            return await _context.UserRelationships
                .Where(r => r.Type == UserRelationshipType.Blocked && r.SourceUserId == userId)
                .Include(r => r.TargetUser)
                    .ThenInclude(u => u.University)
                .Include(r => r.TargetUser)
                    .ThenInclude(u => u.Faculty)
                .Include(r => r.TargetUser)
                    .ThenInclude(u => u.StudyProgram)
                .Include(r => r.TargetUser)
                    .ThenInclude(u => u.StudyYear)
                .ToListAsync();
        }

        public async Task<UserRelationship?> GetFriendRequestAsync(Guid senderId, Guid receiverId)
        {
            return await _context.UserRelationships.FirstOrDefaultAsync(r =>
                r.SourceUserId == senderId &&
                r.TargetUserId == receiverId &&
                r.Type == UserRelationshipType.FriendRequest);
        }

        public async Task DeleteAsync(UserRelationship relationship)
        {
            _context.UserRelationships.Remove(relationship);
            await _context.SaveChangesAsync();
        }

        public async Task<UserRelationship?> GetBlockedRelationshipAsync(Guid userId, Guid targetUserId)
        {
            return await _context.UserRelationships.FirstOrDefaultAsync(r =>
                r.SourceUserId == userId &&
                r.TargetUserId == targetUserId &&
                r.Type == UserRelationshipType.Blocked);
        }

        public async Task<IEnumerable<User>> GetUsersWithDetailsAsync()
        {
            return await _context.Users
                .Include(u => u.UserOptions)
                .ThenInclude(uo => uo.Option)
                .ToListAsync();
        }

        public async Task<List<Guid>> GetExcludedUserIdsAsync(Guid userId)
        {
            var relationshipExcluded = await _context.UserRelationships
                .Where(r =>
                    r.Type == UserRelationshipType.Friend &&
                    (r.SourceUserId == userId || r.TargetUserId == userId)
                    ||
                    r.Type == UserRelationshipType.Blocked &&
                    (r.SourceUserId == userId || r.TargetUserId == userId))
                .Select(r =>
                    r.SourceUserId == userId ? r.TargetUserId : r.SourceUserId)
                .ToListAsync();

            var reportedUsers = await _context.UserReports
                .Where(r => r.ReporterUserId == userId)
                .Select(r => r.ReportedUserId)
                .ToListAsync();

            return relationshipExcluded
                .Concat(reportedUsers)
                .Distinct()
                .ToList();
        }

        public async Task<List<UserRelationship>> GetPendingFriendRequestsAsync(Guid userId)
        {
            return await _context.UserRelationships
                .Include(r => r.SourceUser)
                .Where(r =>
                    r.Type == UserRelationshipType.FriendRequest &&
                    r.TargetUserId == userId)
                .OrderByDescending(r => r.CreatedAt)
                .ToListAsync();
        }

        public async Task<bool> IsBlockedBetweenUsersAsync(Guid userId1, Guid userId2)
        {
            return await _context.UserRelationships.AnyAsync(r =>
                r.Type == UserRelationshipType.Blocked &&
                (
                    (r.SourceUserId == userId1 && r.TargetUserId == userId2) ||
                    (r.SourceUserId == userId2 && r.TargetUserId == userId1)
                ));
        }

        public async Task<UserRelationship?> GetFriendshipAsync(Guid userId1, Guid userId2)
        {
            return await _context.UserRelationships.FirstOrDefaultAsync(r =>
                r.Type == UserRelationshipType.Friend &&
                (
                    (r.SourceUserId == userId1 && r.TargetUserId == userId2) ||
                    (r.SourceUserId == userId2 && r.TargetUserId == userId1)
                ));
        }
    }
}
