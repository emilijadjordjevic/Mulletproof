using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Event;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    internal class UserEventRepository : IUserEventRepository
    {
        private readonly ApplicationDbContext _context;

        public UserEventRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<bool> ExistsAsync(Guid userId, Guid eventId)
        {
            return await _context.UserEvents
                .AnyAsync(ue => ue.UserId == userId && ue.EventId == eventId);
        }

        public async Task AddAsync(UserEvent userEvent)
        {
            _context.UserEvents.Add(userEvent);
            await _context.SaveChangesAsync();
        }

        public async Task RemoveAsync(UserEvent userEvent)
        {
            _context.UserEvents.Remove(userEvent);
            await _context.SaveChangesAsync();
        }

    }
}
