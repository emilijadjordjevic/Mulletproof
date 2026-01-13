using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserSearchService : IUserSearchService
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
                Id = u.Id,
                //Username = u.Username,
                FirstName = u.FirstName, // Dodajemo pravo ime
                LastName = u.LastName,   // Dodajemo prezime
                City = u.City,
                Gender = u.Gender.ToString(), // Pretvaramo enum u string za Android
                ProfileImageUrl = u.ProfileImageUrl,

                // Univerzitet i Fakultet (ID i Name)
                UniversityId = u.Faculty?.UniversityId,
                UniversityName = u.Faculty?.University?.Name,
                FacultyId = u.FacultyId,
                FacultyName = u.Faculty?.Name,

                // Program i Godina (ID i Name/Code)
                StudyProgramId = u.StudyProgramId,
                StudyProgramName = u.StudyProgram?.Name,
                StudyYearId = u.StudyYearId,
                StudyYearCode = u.StudyYear?.Code
            }).ToList();
        }
    }
}
