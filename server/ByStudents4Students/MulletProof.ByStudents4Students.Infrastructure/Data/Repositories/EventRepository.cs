using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Event;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class EventRepository : IEventRepository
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
                .Include(e => e.CreatedByUser)
                .Include(e => e.UserEvents)
                    .ThenInclude(ue => ue.User)
                .FirstOrDefaultAsync(e => e.Id == id);
        }

        //public async Task<List<Event>> GetFilteredAsync(EventFilterDto filter, Guid userId)
        //{
        //    Console.WriteLine("USER ID = " + userId);
        //    var now = DateTime.UtcNow;

        //    IQueryable<Event> query = _context.Events
        //        .Include(e => e.EventOptions)
        //            .ThenInclude(eo => eo.Option)
        //        .Include(e => e.UserEvents)
        //        .Where(e => e.StartTime >= now)
        //        .Where(e => !e.UserEvents.Any(ue => ue.UserId == userId));

        //    if (filter.FromDate.HasValue)
        //        query = query.Where(e => e.StartTime >= filter.FromDate);

        //    if (filter.ToDate.HasValue)
        //        query = query.Where(e => e.StartTime <= filter.ToDate);

        //    if (filter.OptionIds != null && filter.OptionIds.Any())
        //    {
        //        query = query.Where(e =>
        //            e.EventOptions.Any(eo => filter.OptionIds.Contains(eo.OptionId)));
        //    }

        //    return await query
        //        .OrderBy(e => e.StartTime)
        //        .ToListAsync();
        //}

        public async Task<List<Event>> GetFilteredAsync(EventFilterDto filter, Guid userId)
        {
            Console.WriteLine($"Filtering events for USER ID = {userId}");

            var now = DateTime.UtcNow;

            // Startujemo query sa future eventima
            IQueryable<Event> query = _context.Events
                .Where(e => e.StartTime >= now) 
                .Where(e => !_context.UserEvents.Any(ue => ue.EventId == e.Id && ue.UserId == userId)) 
                .Include(e => e.EventOptions)
                    .ThenInclude(eo => eo.Option)
                .Include(e => e.UserEvents);

            // Filter po datumima
            if (filter.FromDate.HasValue)
                query = query.Where(e => e.StartTime >= filter.FromDate.Value);

            if (filter.ToDate.HasValue)
                query = query.Where(e => e.StartTime <= filter.ToDate.Value);

            // Filter po opcijama
            if (filter.OptionIds != null && filter.OptionIds.Any())
            {
                query = query.Where(e => e.EventOptions.Any(eo => filter.OptionIds.Contains(eo.OptionId)));
            }

            // Order po StartTime
            return await query
                .OrderBy(e => e.StartTime)
                .ToListAsync();
        }

        public async Task UpdateAsync(Event @event)
        {
            _context.Events.Update(@event);
            await _context.SaveChangesAsync();
        }

        public async Task<List<Event>> GetMyEventsAsync(Guid userId)
        {
            Console.WriteLine("USER ID = " + userId);
            var now = DateTime.UtcNow;

            //return await _context.Events
            //    .Include(e => e.EventOptions).ThenInclude(eo => eo.Option)
            //    .Include(e => e.UserEvents)
            //    .Where(e =>
            //        e.StartTime >= now &&
            //        e.UserEvents.Any(ue => ue.UserId == userId))
            //    .OrderBy(e => e.StartTime)
            //    .ToListAsync();

            return await _context.Events
                .Where(e => e.StartTime >= DateTime.UtcNow)
                .Where(e => e.UserEvents.Any(ue => ue.UserId == userId))
                .Include(e => e.EventOptions).ThenInclude(eo => eo.Option)
                .Include(e => e.UserEvents)
                .ToListAsync();
        }
    }
}
