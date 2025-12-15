using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserRepository
    {
        Task<User?> GetByEmailAsync(string email);
        Task<User?> GetByIdAsync(Guid id);
        Task AddAsync(User user);
        Task UpdateAsync(User user);
        Task<bool> EmailExistsAsync(string email);
        Task<bool> UsernameExistsAsync(string username);
        Task<IEnumerable<Option>> GetUserOptionsAsync(Guid id);
        Task AddUserOptionAsync(UserOption userOption);
        Task RemoveUserOptionAsync(UserOption userOption);
        Task<User?> GetByIdWithProfileRefsAsync(Guid id);
    }
}