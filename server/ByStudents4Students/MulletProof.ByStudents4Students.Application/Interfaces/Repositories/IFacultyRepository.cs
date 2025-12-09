using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IFacultyRepository
    {
        Task<Faculty?> GetByDomainAsync(string domain);
        Task<Faculty?> GetByIdAsync(Guid id);
    }
}