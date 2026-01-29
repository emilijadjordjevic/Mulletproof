using Microsoft.EntityFrameworkCore;
using MulletProof.ByStudents4Students.Application.DTOs.Location;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
// using MulletProof.ByStudents4Students.Domain.Entities.User;
using MulletProof.ByStudents4Students.Domain.Entities.Users.Enum;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using static MulletProof.ByStudents4Students.Application.Interfaces.Repositories.IUserRepository;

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
                Console.WriteLine($"Error saving User: {ex.Message}");
                Console.WriteLine($"Inner Exception: {ex.InnerException?.Message}");

                throw;
            }
        }

        public async Task<Dictionary<Guid, UserCardDto>> GetUserCardByIdsAsync(IEnumerable<Guid> userIds, CancellationToken ct)
        {
            var ids = userIds.Distinct().ToList();

            return await _context.Users
                .Where(u => ids.Contains(u.Id))
                .Select(u => new
                {
                    u.Id,
                    FullName = (u.FirstName + " " + u.LastName).Trim(),
                    u.ProfileImageUrl
                })
                .ToDictionaryAsync(
                    x => x.Id,
                    x => new UserCardDto(x.FullName, x.ProfileImageUrl),
                    ct
                );
        }

        public async Task<IEnumerable<User>> GetAllExceptAsync(Guid excludedUserId)
        {
            var blockedUserIds = _context.UserRelationships
                .Where(r => (r.SourceUserId == excludedUserId || r.TargetUserId == excludedUserId)
                            && r.Type == UserRelationshipType.Blocked)
                .Select(r => r.SourceUserId == excludedUserId ? r.TargetUserId : r.SourceUserId);

            return await _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .Include(u => u.University)
                .Where(u => u.Id != excludedUserId)
                .Where(u => !blockedUserIds.Contains(u.Id))
                .ToListAsync();
        }

        public async Task<IEnumerable<User>> GetFilteredAsync(Guid excludedUserId, string? city, Guid? universityId)
        {
            var blockedUserIds = _context.UserRelationships
                .Where(r => (r.SourceUserId == excludedUserId || r.TargetUserId == excludedUserId)
                            && r.Type == UserRelationshipType.Blocked)
                .Select(r => r.SourceUserId == excludedUserId ? r.TargetUserId : r.SourceUserId);
            var query = _context.Users
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .Include(u => u.University)
                .Where(u => u.Id != excludedUserId)
                .Where(u => !blockedUserIds.Contains(u.Id));

            if (!string.IsNullOrEmpty(city) && universityId.HasValue)
            {
                query = query.Where(u => u.City == city || u.UniversityId == universityId);
            }
            else if (!string.IsNullOrEmpty(city))
            {
                query = query.Where(u => u.City == city);
            }
            else if (universityId.HasValue)
            {
                query = query.Where(u => u.UniversityId == universityId);
            }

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
                Console.WriteLine(ex);
                throw;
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

        public async Task ReplaceUserOptionsAsync(Guid userId, List<int> optionIds)
        {
            optionIds ??= new List<int>();
            optionIds = optionIds.Where(x => x > 0).Distinct().ToList();

            var currentOptionIds = await _context.UserOptions
                .Where(uo => uo.UserId == userId)
                .Select(uo => uo.OptionId)
                .ToListAsync();

            var toAdd = optionIds.Except(currentOptionIds).ToList();
            var toRemove = currentOptionIds.Except(optionIds).ToList();

            if (toRemove.Count > 0)
            {
                var rowsToRemove = await _context.UserOptions
                    .Where(uo => uo.UserId == userId && toRemove.Contains(uo.OptionId))
                    .ToListAsync();

                _context.UserOptions.RemoveRange(rowsToRemove);
            }

            if (toAdd.Count > 0)
            {
                var rowsToAdd = toAdd.Select(optId => new UserOption
                {
                    UserId = userId,
                    OptionId = optId
                });

                await _context.UserOptions.AddRangeAsync(rowsToAdd);
            }

            await _context.SaveChangesAsync();
        }

        public Task<List<int>> GetOptionIdsByUserIdAsync(Guid userId)
        {
            return _context.UserOptions
                .Where(uo => uo.UserId == userId)
                .Select(uo => uo.OptionId)
                .ToListAsync();
        }

        public async Task UpdatePasswordHashAsync(Guid userId, string newPasswordHash)
        {
            var affected = await _context.Users
                .Where(u => u.Id == userId)
                .ExecuteUpdateAsync(setters => setters
                    .SetProperty(u => u.PasswordHash, newPasswordHash));

            if (affected == 0)
                throw new NotFoundException("User not found");
        }

        public async Task DeleteAsync(Guid userId)
        {
            var user = await _context.Users.FirstOrDefaultAsync(u => u.Id == userId);
            if (user == null) return;

            _context.Users.Remove(user);
            await _context.SaveChangesAsync();
        }

        public async Task DeleteAsync(User user, CancellationToken ct = default)
        {
            _context.Users.Remove(user);
            await _context.SaveChangesAsync(ct);
        }

        public async Task<List<User>> SearchByFullNameAsync(Guid currentUserId, string query, int limit, CancellationToken ct = default)
        {
            query = query.Trim();

            var pattern = $"%{query}%";

            return await _context.Users
                .AsNoTracking()
                .Where(u => u.Id != currentUserId)
                .Where(u => EF.Functions.ILike(u.FirstName + " " + u.LastName, pattern))
                .Include(u => u.University)
                .Include(u => u.Faculty)
                .Include(u => u.StudyProgram)
                .Include(u => u.StudyYear)
                .OrderBy(u => u.LastName)
                .ThenBy(u => u.FirstName)
                .Take(limit)
                .ToListAsync(ct);
        }

        public async Task<Dictionary<Guid, string>> GetFullNamesByIdsAsync(IEnumerable<Guid> ids, CancellationToken ct = default)
        {
            var idList = ids.Distinct().ToList();
            if (idList.Count == 0) return new Dictionary<Guid, string>();

            return await _context.Users
                .AsNoTracking()
                .Where(u => idList.Contains(u.Id))
                .Select(u => new { u.Id, FullName = (u.FirstName + " " + u.LastName).Trim() })
                .ToDictionaryAsync(x => x.Id, x => x.FullName, ct);
        }

        public async Task<string?> GetFullNameByIdAsync(Guid userId, CancellationToken ct)
        {
            return await _context.Users
            .AsNoTracking()
            .Where(u => u.Id == userId)
            .Select(u =>
                ((u.FirstName ?? "") + " " + (u.LastName ?? "")).Trim()
            )
            .FirstOrDefaultAsync(ct);
        }

        public async Task ChangeStatusAsync(Guid userId, UserStatus newStatus)
        {
            var user = await _context.Users
                .FirstOrDefaultAsync(u => u.Id == userId);

            if (user == null)
                throw new NotFoundException("User not found");

            user.Status = newStatus;
            user.StatusUpdatedAt = DateTime.UtcNow;

            await _context.SaveChangesAsync();
        }

        public async Task<UserStatusDto> GetStatusAsync(Guid userId)
        {
            var result = await _context.Users
                .Where(u => u.Id == userId)
                .Select(u => new UserStatusDto
                {
                    Status = u.Status,
                    UpdatedAt = u.StatusUpdatedAt
                })
                .FirstOrDefaultAsync();

            if (result == null)
                throw new NotFoundException("User not found");

            return result;
        }

        public async Task UpdateLocationAsync(Guid userId, double lat, double lon, double? accuracyMeters, UserLocationSource source, bool isVisible, CancellationToken ct)
        {
            if (lat is < -90 or > 90) throw new BadRequestException("Invalid latitude.");
            if (lon is < -180 or > 180) throw new BadRequestException("Invalid longitude.");

            var affected = await _context.Users
                .Where(u => u.Id == userId)
                .ExecuteUpdateAsync(s => s
                    .SetProperty(u => u.Latitude, lat)
                    .SetProperty(u => u.Longitude, lon)
                    .SetProperty(u => u.LocationAccuracyMeters, accuracyMeters)
                    .SetProperty(u => u.LocationSource, source)
                    .SetProperty(u => u.IsLocationVisible, isVisible)
                    .SetProperty(u => u.LocationUpdatedAt, DateTimeOffset.UtcNow), ct);

            if (affected == 0) throw new NotFoundException("User not found");
        }

        public async Task ClearLocationAsync(Guid userId, CancellationToken ct)
        {
            var affected = await _context.Users
                .Where(u => u.Id == userId)
                .ExecuteUpdateAsync(s => s
                    .SetProperty(u => u.Latitude, (double?)null)
                    .SetProperty(u => u.Longitude, (double?)null)
                    .SetProperty(u => u.LocationAccuracyMeters, (double?)null)
                    .SetProperty(u => u.LocationSource, (UserLocationSource?)null)
                    .SetProperty(u => u.LocationUpdatedAt, DateTimeOffset.UtcNow), ct);

            if (affected == 0) throw new NotFoundException("User not found");
        }

        public async Task<List<NearbyUserDto>> GetNearbyAsync(
            Guid currentUserId,
            double lat,
            double lon,
            double radiusMeters,
            int limit,
            CancellationToken ct)
        {
            if (lat is < -90 or > 90) throw new BadRequestException("Invalid latitude.");
            if (lon is < -180 or > 180) throw new BadRequestException("Invalid longitude.");

            radiusMeters = Math.Clamp(radiusMeters, 50, 50_000);
            limit = Math.Clamp(limit, 1, 100);

            const double R = 6371000.0;
            var latRad = lat * (Math.PI / 180.0);
            var lonRad = lon * (Math.PI / 180.0);

            var blockedUserIds = _context.UserRelationships
                .Where(r => (r.SourceUserId == currentUserId || r.TargetUserId == currentUserId)
                            && r.Type == UserRelationshipType.Blocked)
                .Select(r => r.SourceUserId == currentUserId ? r.TargetUserId : r.SourceUserId);

            var rows = await _context.Users
                .AsNoTracking()
                .Where(u => u.Id != currentUserId)
                .Where(u => u.IsLocationVisible)
                .Where(u => u.Latitude != null && u.Longitude != null)
                .Where(u => !blockedUserIds.Contains(u.Id))
                .Select(u => new
                {
                    u.Id,
                    u.FirstName,
                    u.LastName,
                    u.ProfileImageUrl,
                    u.City,
                    FacultyName = u.Faculty != null ? u.Faculty.Name : null,
                    Lat = u.Latitude!.Value,
                    Lon = u.Longitude!.Value,

                    Dist =
                        2.0 * R * Math.Asin(Math.Sqrt(
                        Math.Pow(Math.Sin(((u.Latitude!.Value * (Math.PI / 180.0)) - latRad) / 2.0), 2.0) +
                        Math.Cos(latRad) * Math.Cos(u.Latitude!.Value * (Math.PI / 180.0)) *
                        Math.Pow(Math.Sin(((u.Longitude!.Value * (Math.PI / 180.0)) - lonRad) / 2.0), 2.0)
                    ))
                })
                .Where(x => x.Dist <= radiusMeters)
                .OrderBy(x => x.Dist)
                .Take(limit)
                .ToListAsync(ct);

            return rows.Select(x => new NearbyUserDto(
                 x.Id,
                 x.FirstName,
                 x.LastName,
                 x.ProfileImageUrl,
                 x.City,
                 x.FacultyName,
                 x.Lat,
                 x.Lon,
                 x.Dist
             )).ToList();
        }

        public async Task<MyLocationDto?> GetMyLocationAsync(Guid userId, CancellationToken ct)
        {
            return await _context.Users
                .AsNoTracking()
                .Where(u => u.Id == userId)
                .Select(u => new MyLocationDto(
                    u.Latitude,
                    u.Longitude,
                    u.LocationAccuracyMeters,
                    u.LocationSource != null ? u.LocationSource.ToString() : null,
                    u.LocationUpdatedAt,
                    u.IsLocationVisible
                ))
                .FirstOrDefaultAsync(ct);
        }

        public async Task<List<User>> GetByIdsAsync(List<Guid> ids, CancellationToken ct)
        {
            return await _context.Users
                .Where(u => ids.Contains(u.Id))
                .ToListAsync(ct);
        }

        public async Task SetPresenceOnlineAsync(Guid userId, CancellationToken ct)
        {
            var affected = await _context.Users
                .Where(u => u.Id == userId)
                .ExecuteUpdateAsync(s => s
                    .SetProperty(u => u.PresenceStatus, UserPresenceStatus.Online)
                    .SetProperty(u => u.PresenceUpdatedAt, DateTimeOffset.UtcNow)
                , ct);

            if (affected == 0) throw new NotFoundException("User not found");
        }

        public async Task SetPresenceOfflineAsync(Guid userId, DateTimeOffset lastSeenAt, CancellationToken ct)
        {
            var affected = await _context.Users
                .Where(u => u.Id == userId)
                .ExecuteUpdateAsync(s => s
                    .SetProperty(u => u.PresenceStatus, UserPresenceStatus.Offline)
                    .SetProperty(u => u.PresenceUpdatedAt, DateTimeOffset.UtcNow)
                    .SetProperty(u => u.LastSeenAt, lastSeenAt)
                , ct);

            if (affected == 0) throw new NotFoundException("User not found");
        }
    }
}