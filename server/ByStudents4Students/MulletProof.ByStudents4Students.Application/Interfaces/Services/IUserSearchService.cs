using MulletProof.ByStudents4Students.Application.DTOs.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserSearchService
    {
        Task<IReadOnlyList<UserSearchResultDto>> SearchAsync(Guid currentUserId, UserSearchRequestDto filters);
    }
}
