using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Notifications
{
    public class NotificationDeviceRepository
    {
        private readonly ApplicationDbContext _context;

        public NotificationDeviceRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<List<NotificationDevice>> GetUserDevicesAsync(Guid userId)
        {
            return await _context.NotificationDevices
                .Where(d => d.UserId == userId)
                .ToListAsync();
        }

        public async Task<NotificationDevice?> GetByTokenAsync(string deviceToken)
        {
            return await _context.NotificationDevices
                .FirstOrDefaultAsync(d => d.DeviceToken == deviceToken);
        }

        public async Task AddAsync(NotificationDevice device)
        {
            await _context.NotificationDevices.AddAsync(device);
            await _context.SaveChangesAsync();
        }

        public async Task UpdateLastActiveAsync(Guid deviceId)
        {
            var device = await _context.NotificationDevices.FindAsync(deviceId);
            if (device != null)
            {
                device.LastActiveAt = DateTime.UtcNow;
                await _context.SaveChangesAsync();
            }
        }

        public async Task RemoveAsync(Guid deviceId)
        {
            var device = await _context.NotificationDevices.FindAsync(deviceId);
            if (device != null)
            {
                _context.NotificationDevices.Remove(device);
                await _context.SaveChangesAsync();
            }
        }

        public async Task RemoveByTokenAsync(string deviceToken)
        {
            var device = await GetByTokenAsync(deviceToken);
            if (device != null)
            {
                _context.NotificationDevices.Remove(device);
                await _context.SaveChangesAsync();
            }
        }

        public async Task SaveChangesAsync()
        {
            await _context.SaveChangesAsync();
        }
    }
}
