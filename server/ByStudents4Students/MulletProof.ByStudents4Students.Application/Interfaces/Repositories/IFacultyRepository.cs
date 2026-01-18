using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IFacultyRepository
    {
        Task<Faculty?> GetByDomainAsync(string domain);
        Task<Faculty?> GetByIdAsync(Guid id);
        Task<List<Faculty>> GetByUniversityIdAsync(Guid universityId);
        Task<List<Faculty>> GetAllAsync();
    }
}