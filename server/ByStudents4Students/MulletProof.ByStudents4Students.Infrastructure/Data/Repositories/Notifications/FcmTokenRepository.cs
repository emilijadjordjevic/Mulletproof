using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Notifications
{
    public class FcmTokenRepository : IFcmTokenRepository
    {
        private readonly ApplicationDbContext _db;

        public FcmTokenRepository(ApplicationDbContext db) => _db = db;
        public async Task DeactivateTokenAsync(string token, CancellationToken ct = default)
        {
            var existing = await _db.FcmTokens
                .FirstOrDefaultAsync(t => t.Token == token, ct);

            if (existing != null)
            {
                existing.IsActive = false;
                existing.UpdatedAt = DateTimeOffset.UtcNow;
            }
        }

        public async Task<List<string>> GetActiveTokensForUserAsync(Guid userId, CancellationToken ct)
        {
            return await _db.FcmTokens
                .AsNoTracking()
                .Where(t => t.UserId == userId && t.IsActive)
                .Select(t => t.Token)
                .ToListAsync(ct);
        }

        public Task SaveChangesAsync(CancellationToken ct) => _db.SaveChangesAsync(ct);

        public async Task UpsertTokenAsync(Guid userId, string token, CancellationToken ct)
        {
            var existing = await _db.FcmTokens
                .FirstOrDefaultAsync(t => t.Token == token, ct);

            if (existing != null)
            {
                existing.UserId = userId;
                existing.UpdatedAt = DateTimeOffset.UtcNow;
                existing.IsActive = true;
            }
            else
            {
                await _db.FcmTokens.AddAsync(new UserFcmToken
                {
                    Id = Guid.NewGuid(),
                    UserId = userId,
                    Token = token,
                    CreatedAt = DateTimeOffset.UtcNow,
                    UpdatedAt = DateTimeOffset.UtcNow,
                    IsActive = true
                }, ct);
            }
        }
    }
}
