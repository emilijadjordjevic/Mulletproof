using MulletProof.ByStudents4Students.Application.DTOs.Location;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserLocationService
    {
        Task UpdateMyLocationAsync(Guid userId, UpdateMyLocationRequest req, CancellationToken ct);
        Task ClearMyLocationAsync(Guid userId, CancellationToken ct);
        Task<List<NearbyUserDto>> GetNearbyAsync(Guid userId, double radiusMeters, int limit, CancellationToken ct);
        Task<MyLocationDto> GetMyLocationAsync(Guid userId, CancellationToken ct = default);
    }
}