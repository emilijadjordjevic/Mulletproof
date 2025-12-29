using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    internal class EventRepository : IEventRepository
    {
        private readonly ApplicationDbContext _context;

        public EventRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task AddAsync(Event @event)
        {
            _context.Events.Add(@event);
            await _context.SaveChangesAsync();
        }

        public async Task<Event?> GetByIdAsync(Guid id)
        {
            return await _context.Events
                .Include(e => e.EventOptions)
                   .ThenInclude(eo => eo.Option)
                .Include(e => e.UserEvents)
                .FirstOrDefaultAsync(e => e.Id == id);
        }

        public async Task<List<Event>> GetFilteredAsync(EventFilterDto filter)
        {
            IQueryable<Event> query = _context.Events
                .Include(e => e.EventOptions)
                    .ThenInclude(eo => eo.Option)
                .Include(e => e.UserEvents);

            if (filter.UniversityId.HasValue)
                query = query.Where(e => e.UniversityId == filter.UniversityId);

            if (filter.FacultyId.HasValue)
                query = query.Where(e => e.FacultyId == filter.FacultyId);

            if (filter.StudyProgramId.HasValue)
                query = query.Where(e => e.StudyProgramId == filter.StudyProgramId);

            if (filter.StudyYearId.HasValue)
                query = query.Where(e => e.StudyYearId == filter.StudyYearId);

            if (filter.FromDate.HasValue)
                query = query.Where(e => e.StartTime >= filter.FromDate);

            if (filter.ToDate.HasValue)
                query = query.Where(e => e.StartTime <= filter.ToDate);

            if (filter.OptionIds != null && filter.OptionIds.Any())
            {
                query = query.Where(e =>
                    e.EventOptions.Any(eo => filter.OptionIds.Contains(eo.OptionId)));
            }

            return await query
                .OrderBy(e => e.StartTime)
                .ToListAsync();
        }
    }
}
