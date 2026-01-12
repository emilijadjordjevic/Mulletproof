using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserSearchRepository : IUserSearchRepository
    {
        private readonly ApplicationDbContext _context;

        public UserSearchRepository(ApplicationDbContext context)
        {
            _context = context;
        }

        public async Task<List<User>> SearchUsersAsync(UserSearchRequestDto filters, Guid currentUserId, List<Guid> excludedUserIds)
        {
            IQueryable<User> query = _context.Users
                .Include(u => u.University)
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)      
                .Include(u => u.StudyYear)         
                .Include(u => u.UserOptions);

            query = query.Where(u => u.Id != currentUserId);

            if (excludedUserIds.Any())
                query = query.Where(u => !excludedUserIds.Contains(u.Id));

            if (filters.UniversityId.HasValue)
                query = query.Where(u => u.UniversityId == filters.UniversityId);

            if (filters.FacultyId.HasValue)
                query = query.Where(u => u.FacultyId == filters.FacultyId);

            if (!string.IsNullOrWhiteSpace(filters.City))
                query = query.Where(u => u.City == filters.City);

            if (filters.Gender.HasValue)
                query = query.Where(u => u.Gender == filters.Gender);

            if (filters.StudyYearId.HasValue)
                query = query.Where(u => u.StudyYearId == filters.StudyYearId);

            if (filters.OptionId.HasValue)
            {
                query = query.Where(u =>
                    u.UserOptions.Any(uo => uo.OptionId == filters.OptionId));
            }

            return await query.ToListAsync();
        }
    }
}
