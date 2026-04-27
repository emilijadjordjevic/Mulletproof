using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class StudyYearRepository : IStudyYearRepository
    {
        private readonly ApplicationDbContext _context;

        public StudyYearRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<List<StudyYear>> GetAllAsync()
        {
            return await _context.StudyYears
                .OrderBy(y => y.Code)
                .ToListAsync();
        }

        public async Task<StudyYear?> GetByIdAsync(Guid id)
        {
            return await _context.StudyYears
                .Include(y => y.StudyProgram)
                .FirstOrDefaultAsync(y => y.Id == id);
        }

        public async Task<List<StudyYear>> GetByStudyProgramIdAsync(Guid studyProgramId)
        {
            return await _context.StudyYears
                .Where(y => y.StudyProgramId == studyProgramId)
                .OrderBy(y => y.YearNumber)
                .ToListAsync();
        }
    }
}