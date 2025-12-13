using MulletProof.ByStudents4Students.Application.DTOs.Other;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface ICategoryService
    {
        Task<IEnumerable<CategoryDto>> GetAllCategoriesAsync();
        Task<IEnumerable<OptionDto>> GetOptionsByCategoryIdAsync(int categoryId);
    }
}
