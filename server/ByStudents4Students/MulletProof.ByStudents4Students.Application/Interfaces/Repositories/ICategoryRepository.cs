using MulletProof.ByStudents4Students.Domain.Entities;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface ICategoryRepository
    {
        Task<IEnumerable<Category>> GetAllCategoriesWithOptionsAsync();
        Task<IEnumerable<Option>> GetOptionsByCategoryIdAsync(int categoryId);
    }
}
