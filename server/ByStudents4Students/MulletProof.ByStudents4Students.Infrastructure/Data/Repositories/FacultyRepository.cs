using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.University;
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
    }
}