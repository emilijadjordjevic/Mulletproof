using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserSearchRepository
    {
        Task<List<User>> SearchUsersAsync(UserSearchRequestDto filters, Guid currentUserId, List<Guid> excludedUserIds);
    }
}
