using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class FacultyRepository : IFacultyRepository
    {
        private readonly ApplicationDbContext _context;

        public FacultyRepository(ApplicationDbContext ctx)
        {
            _context = ctx;
        }

        public async Task<Faculty?> GetByDomainAsync(string domain)
        {
            domain = domain.Trim().ToLowerInvariant();

            return await _context.Faculties
                .Include(f => f.University)
                .FirstOrDefaultAsync(f => f.EmailDomain == domain);
        }

        public async Task<Faculty?> GetByIdAsync(Guid id)
        {
            return await _context.Faculties
                .Include(f => f.University)
                .Include(f => f.StudyPrograms)
                    .ThenInclude(sp => sp.Years)
                .AsNoTracking()
                .FirstOrDefaultAsync(f => f.Id == id);
        }

        public async Task<List<Faculty>> GetByUniversityIdAsync(Guid universityId)
        {
            return await _context.Faculties
                .Where(f => f.University.Id == universityId) 
                .ToListAsync();
        }

        public async Task<List<Faculty>> GetAllAsync()
        {
            return await _context.Faculties
                .OrderBy(f => f.Name)
                .AsNoTracking()
                .ToListAsync();
        }
    }
}