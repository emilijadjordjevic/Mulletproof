using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class StudyProgramRepository : IStudyProgramRepository
    {
        private readonly ApplicationDbContext _context;

        public StudyProgramRepository(ApplicationDbContext context)
        {
            _context = context;
        }
        public async Task<List<StudyProgram>> GetByFacultyIdAsync(Guid facultyId)
        {
            return await _context.StudyPrograms
                .Where(sp => sp.FacultyId == facultyId)
                .Include(sp => sp.Years)
                .AsNoTracking()
                .OrderBy(sp => sp.Name)
                .ToListAsync();
        }

        public async Task<StudyProgram?> GetByIdAsync(Guid id)
        {
            return await _context.StudyPrograms
                .Include(sp => sp.Years)
                .AsNoTracking()
                .FirstOrDefaultAsync(sp => sp.Id == id);
        }
    }
}