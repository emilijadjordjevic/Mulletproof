using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Notifications
{
    public class NotificationPreferenceRepository
    {
        private readonly ApplicationDbContext _context;

        public NotificationPreferenceRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<List<NotificationPreference>> GetUserPreferencesAsync(Guid userId)
        {
            return await _context.NotificationPreferences
                .Where(p => p.UserId == userId)
                .ToListAsync();
        }

        public async Task<NotificationPreference?> GetPreferenceAsync(Guid userId, NotificationType type)
        {
            return await _context.NotificationPreferences
                .FirstOrDefaultAsync(p => p.UserId == userId && p.NotificationType == type);
        }

        public async Task UpsertAsync(NotificationPreference preference)
        {
            var existing = await GetPreferenceAsync(preference.UserId, preference.NotificationType);

            if (existing != null)
            {
                existing.EnableInApp = preference.EnableInApp;
                existing.EnablePush = preference.EnablePush;
                existing.EnableEmail = preference.EnableEmail;
                existing.EnableRealtime = preference.EnableRealtime;
                existing.EnableDigest = preference.EnableDigest;
                _context.NotificationPreferences.Update(existing);
            }
            else
            {
                await _context.NotificationPreferences.AddAsync(preference);
            }

            await _context.SaveChangesAsync();
        }

        public async Task SaveChangesAsync()
        {
            await _context.SaveChangesAsync();
        }
    }
}
