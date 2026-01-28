using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Domain.Entities.Category;
using MulletProof.ByStudents4Students.Domain.Entities.Users.Enum;
using MulletProof.ByStudents4Students.Application.DTOs.Location;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories
{
    public interface IUserRepository
    {
        Task<User?> GetByEmailAsync(string email);
        Task<User?> GetByIdAsync(Guid id);
        Task AddAsync(User user);
        Task UpdateAsync(User user);
        Task<IEnumerable<User>> GetAllExceptAsync(Guid excludedUserId);
        Task<IEnumerable<User>> GetFilteredAsync(Guid excludedUserId, string? city, Guid? universityId);
        Task<bool> EmailExistsAsync(string email);
        Task<bool> UsernameExistsAsync(string username);
        Task<IEnumerable<Option>> GetUserOptionsAsync(Guid id);
        Task AddUserOptionAsync(UserOption userOption);
        Task RemoveUserOptionAsync(UserOption userOption);
        Task ReplaceUserOptionsAsync(Guid userId, List<int> optionIds);
        Task<User?> GetByIdWithProfileRefsAsync(Guid id);
        Task<List<User>> GetByIdsAsync(List<Guid> ids, CancellationToken ct);
        Task<List<int>> GetOptionIdsByUserIdAsync(Guid userId);
        Task UpdatePasswordHashAsync(Guid userId, string passwordHash);
        Task DeleteAsync(User user, CancellationToken ct = default);
        Task<List<User>> SearchByFullNameAsync(Guid currentUserId, string query, int limit, CancellationToken ct = default);
        Task<Dictionary<Guid, string>> GetFullNamesByIdsAsync(IEnumerable<Guid> ids, CancellationToken ct = default);
        Task<string?> GetFullNameByIdAsync(Guid userId, CancellationToken ct);
        Task<UserStatusDto> GetStatusAsync(Guid userId);
        Task ChangeStatusAsync(Guid userId, UserStatus newStatus);

        Task UpdateLocationAsync(Guid userId, double lat, double lon, double? accuracyMeters, UserLocationSource source, bool isVisible, CancellationToken ct);
        Task ClearLocationAsync(Guid userId, CancellationToken ct);

        public record UserCardDto(string? FullName, string? ProfileImageUrl);

        Task<Dictionary<Guid, UserCardDto>> GetUserCardByIdsAsync(IEnumerable<Guid> userIds, CancellationToken ct);

        Task<List<(User user, double distanceMeters)>> GetNearbyAsync(
            Guid currentUserId,
            double lat,
            double lon,
            double radiusMeters,
            int limit,
            CancellationToken ct = default);

        Task<MyLocationDto?> GetMyLocationAsync(Guid userId, CancellationToken ct = default);
        Task SetPresenceOnlineAsync(Guid userId, CancellationToken ct);
        Task SetPresenceOfflineAsync(Guid userId, DateTimeOffset lastSeenAt, CancellationToken ct);
    }
}