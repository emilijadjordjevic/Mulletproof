using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class VerificationRepository : IVerificationRepository
    {
        private readonly ApplicationDbContext _db;

        public VerificationRepository(ApplicationDbContext db)
        {
            _db = db;
        }
        public async Task AddAsync(EmailVerificationToken token)
        {
            try
            {
                await _db.EmailVerificationTokens.AddAsync(token);
                await _db.SaveChangesAsync();
            }
            catch (Exception ex)
            {
                Console.WriteLine($"Error saving token: {ex.Message}");
                Console.WriteLine($"Inner exception: {ex.InnerException?.Message}");
                throw; // rethrow so you still see the stack trace
            }
        }

        public async Task<EmailVerificationToken?> GetByTokenAsync(string token)
        {
            return await _db.EmailVerificationTokens.FirstOrDefaultAsync(t => t.Token == token);
        }

        public async Task<EmailVerificationToken?> GetLatestByEmailAsync(string email)
        {
            return await _db.EmailVerificationTokens
            .Where(t => t.Email == email)
            .OrderByDescending(t => t.ExpiresAt)
            .FirstOrDefaultAsync();
        }

        public Task UpdateAsync(EmailVerificationToken token)
        {
            _db.EmailVerificationTokens.Update(token);
            return Task.CompletedTask;
        }
    }
}