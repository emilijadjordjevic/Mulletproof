using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface ICategoryRepository
    {
        Task<IEnumerable<Category>> GetAllCategoriesWithOptionsAsync();
        Task<IEnumerable<Option>> GetOptionsByCategoryIdAsync(int categoryId);
        Task<List<Option>> GetOptionsByIdsAsync(IEnumerable<int> optionIds);
    }
}
