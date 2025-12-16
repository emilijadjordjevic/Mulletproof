using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.Application.Services
{
    internal class UserSearchService : IUserSearchService
    {
        private readonly IUserSearchRepository _searchRepository;
        private readonly IUserRelationshipRepository _relationshipRepository;

        public UserSearchService(IUserSearchRepository searchRepository, IUserRelationshipRepository relationshipRepository)
        {
            _searchRepository = searchRepository;
            _relationshipRepository = relationshipRepository;
        }

        public async Task<IReadOnlyList<UserSearchResultDto>> SearchAsync(Guid currentUserId, UserSearchRequestDto filters)
        {
            var excludedUserIds = await _relationshipRepository.GetExcludedUserIdsAsync(currentUserId);

            var users = await _searchRepository.SearchUsersAsync(filters, currentUserId, excludedUserIds);

            return users.Select(u => new UserSearchResultDto
            {
                UserId = u.Id,
                Username = u.Username,
                City = u.City,
                ProfileImageUrl = u.ProfileImageUrl,
                UniversityName = u.University?.Name,
                FacultyName = u.Faculty?.Name
            }).ToList();
        }
    }
}
