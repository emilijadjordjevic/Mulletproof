using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Domain.Entities.User;
using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserRepository : IUserRepository
    {
        private readonly ApplicationDbContext _context;

        public UserRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task AddAsync(User user)
        {
            try
            {
                _context.Users.Add(user);
                await _context.SaveChangesAsync();
            }
            catch (Exception ex)
            {
                // Log to console for debugging
                Console.WriteLine($"Error saving User: {ex.Message}");
                Console.WriteLine($"Inner Exception: {ex.InnerException?.Message}");

                // Optionally rethrow so you see the full stack trace
                throw;
            }
        }

        public async Task<IEnumerable<User>> GetAllExceptAsync(Guid excludedUserId)
        {
            return await _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .Include(u => u.University)
                .Where(u => u.Id != excludedUserId)
                .ToListAsync();
        }

        public async Task<IEnumerable<User>> GetFilteredAsync(Guid excludedUserId, string? city, Guid? universityId)
        {
            var query = _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .Include(u => u.University)
                .Where(u => u.Id != excludedUserId);

            if (!string.IsNullOrEmpty(city))
                query = query.Where(u => u.City == city);

            if (universityId.HasValue)
                query = query.Where(u => u.UniversityId == universityId);

            return await query.ToListAsync();
        }


        public async Task<User> CreateAsync(User user)
        {
            await _context.Users.AddAsync(user);
            await _context.SaveChangesAsync();
            return user;
        }

        public async Task<bool> EmailExistsAsync(string email)
        {
            try
            {
                return await _context.Users.AnyAsync(u => u.Email == email);
            }
            catch (Exception ex)
            {
                // Log the exception somewhere, e.g., console for now
                Console.WriteLine(ex);
                throw; // rethrow to keep behavior but see details in output
            }
        }

        public async Task<User?> GetByEmailAsync(string email)
        {
            try
            {
                return await _context.Users
                    .AsNoTracking()
                    .FirstOrDefaultAsync(u => u.Email == email);
            }
            catch (Exception ex)
            {
                Console.WriteLine("=== EF DATABASE INFO ===");
                Console.WriteLine($"Provider: {_context.Database.ProviderName}");
                Console.WriteLine($"Connection string: {_context.Database.GetConnectionString()}");

                Console.WriteLine("GetByEmailAsync failed.");
                Console.WriteLine($"Email: '{email}'");
                Console.WriteLine($"Exception: {ex.GetType().FullName}: {ex.Message}");
                Console.WriteLine($"Inner: {ex.InnerException?.GetType().FullName}: {ex.InnerException?.Message}");
                throw;
            }
        }

        public async Task<User?> GetByIdAsync(Guid id)
        {
            return await _context.Users.FirstOrDefaultAsync(u => u.Id == id);
        }

        public async Task<User?> GetByUsernameAsync(string username)
        {
            return await _context.Users
                .FirstOrDefaultAsync(u => u.Username == username);
        }

        public async Task UpdateAsync(User user)
        {
            _context.Users.Update(user);
            await _context.SaveChangesAsync();
        }

        public async Task<bool> UsernameExistsAsync(string username)
        {
            return await _context.Users.AnyAsync(u => u.Username == username);
        }

        public async Task<IEnumerable<Option>> GetUserOptionsAsync(Guid id)
        {
            return await _context.UserOptions
                .Where(uo => uo.UserId == id)
                .Select(uo => uo.Option)
                .ToListAsync();
        }

        public async Task AddUserOptionAsync(UserOption userOption)
        {
            await _context.UserOptions.AddAsync(userOption);
            await _context.SaveChangesAsync();
        }

        public async Task RemoveUserOptionAsync(UserOption userOption)
        {
            _context.UserOptions.Remove(userOption);
            await _context.SaveChangesAsync();
        }

        public async Task<User?> GetByIdWithProfileRefsAsync(Guid id)
        {
            return await _context.Users
                .Include(u => u.University)
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .FirstOrDefaultAsync(u => u.Id == id);
            
        }
    }
}