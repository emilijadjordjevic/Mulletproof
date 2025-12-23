using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class CategoryRepository : ICategoryRepository
    {
        private readonly ApplicationDbContext _context;

        public CategoryRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<IEnumerable<Category>> GetAllCategoriesWithOptionsAsync()
        {
            return await _context.Categories
                .Include(c => c.Options)
                .ToListAsync();
        }

        public async Task<IEnumerable<Option>> GetOptionsByCategoryIdAsync(int categoryId)
        {
            return await _context.Options
                .Include(o => o.Category)
                .Where(o => o.Category != null && o.CategoryId == categoryId)
                .ToListAsync();
        }

        public async Task<List<Option>> GetOptionsByIdsAsync(IEnumerable<int> optionIds)
        {
            return await _context.Options
                        .Where(o => optionIds.Contains(o.Id))
                        .ToListAsync();
        }
    }
}
