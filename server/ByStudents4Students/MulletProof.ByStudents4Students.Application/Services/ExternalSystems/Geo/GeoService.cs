using MulletProof.ByStudents4Students.Application.DTOs.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.ExternalSystems.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Geo;

namespace MulletProof.ByStudents4Students.Application.Services.ExternalSystems.Geo
{
    public class GeoService : IGeoService
    {
        private readonly IGeoProvider _geo;

        public GeoService(IGeoProvider geo)
        {
            _geo = geo;
        }

        public Task<ReverseGeocodeDto?> ReverseAsync(double lat, double lon, CancellationToken ct = default)
        {
            if (lat is < -90 or > 90) return Task.FromResult<ReverseGeocodeDto?>(null);
            if (lon is < -180 or > 180) return Task.FromResult<ReverseGeocodeDto?>(null);

            return _geo.ReverseGeocodeAsync(lat, lon, ct);
        }

        public Task<IReadOnlyList<CitySuggestionDto>> SearchCitiesAsync(string query, int limit, CancellationToken ct = default)
        {
            query = (query ?? "").Trim();
            limit = Math.Clamp(limit, 1, 30);

            //if (query.Length < 2) return Task.FromResult<IReadOnlyList<CitySuggestionDto>>(Array.Empty<CitySuggestionDto>());

            return _geo.SearchCitiesInSerbiaAsync(query, limit, ct);
        }
    }
}