using MulletProof.ByStudents4Students.Application.DTOs.Location;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserLocationService : IUserLocationService
    {
        private readonly IUserRepository _users;

        public UserLocationService(IUserRepository users) => _users = users;

        public Task UpdateMyLocationAsync(Guid userId, UpdateMyLocationRequest req, CancellationToken ct)
            => _users.UpdateLocationAsync(userId, req.Lat, req.Lon, req.AccuracyMeters, req.Source, req.IsVisible, ct);

        public Task ClearMyLocationAsync(Guid userId, CancellationToken ct)
            => _users.ClearLocationAsync(userId, ct);

        //public async Task<IReadOnlyList<NearbyUserDto>> GetNearbyAsync(Guid userId, double lat, double lon, double radiusMeters, int limit, CancellationToken ct)
        //{
        //    var rows = await _users.GetNearbyAsync(userId, lat, lon, radiusMeters, limit, ct);

        //    return rows.Select(x => new NearbyUserDto(
        //        x.user.Id,
        //        x.user.FirstName,
        //        x.user.LastName,
        //        x.user.ProfileImageUrl,
        //        x.user.Latitude!.Value,
        //        x.user.Longitude!.Value,
        //        x.distanceMeters
        //    )).ToList();
        //}

        public async Task<MyLocationDto> GetMyLocationAsync(Guid userId, CancellationToken ct)
        {
            var dto = await _users.GetMyLocationAsync(userId, ct);
            return dto ?? new MyLocationDto(null, null, null, null, null, false);
        }

        public async Task<List<NearbyUserDto>> GetNearbyAsync(Guid userId, double radiusMeters, int limit, CancellationToken ct)
        {
            var myLocation = await _users.GetMyLocationAsync(userId, ct);

            if (myLocation?.Lat == null || myLocation.Lon == null)
            {
                throw new BadRequestException("You must set your location before finding nearby users.");
            }

            var rows = await _users.GetNearbyAsync(userId, myLocation.Lat.Value, myLocation.Lon.Value, radiusMeters, limit, ct);

            return rows.Select(x => new NearbyUserDto(
                x.user.Id,
                x.user.FirstName,
                x.user.LastName,
                x.user.ProfileImageUrl,
                x.user.City,
                x.user.Faculty?.Name,
                x.user.Latitude!.Value,
                x.user.Longitude!.Value,
                x.distanceMeters
            )).ToList();
        }
    }
}