using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserEventRepository
    {
        Task<bool> ExistsAsync(Guid userId, Guid eventId);
        Task AddAsync(UserEvent userEvent);
        Task RemoveAsync(UserEvent userEvent);
    }
}
