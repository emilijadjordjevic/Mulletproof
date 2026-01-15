using MulletProof.ByStudents4Students.Application.DTOs.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.ExternalSystems.Geo;
using MulletProof.ByStudents4Students.Common.Constants;
using System.Globalization;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.ExternalSystems.Geo
{
    public sealed class NominatimGeoProvider : IGeoProvider
    {
        private readonly NominatimClient _client;

        public NominatimGeoProvider(NominatimClient client)
        {
            _client = client;
        }

        public async Task<IReadOnlyList<CitySuggestionDto>> SearchCitiesInSerbiaAsync(string query, int limit = 10, CancellationToken ct = default)
        {
            var raw = await _client.SearchAsync(query, limit: Math.Min(limit * 4, 50), ct);

            var results = raw
                .Where(r => r.Type != null && ApplicationConstants.AllowedTypes.Contains(r.Type))
                .Select(r =>
                {
                    var name = r.Name ?? (r.DisplayName ?? "").Split(',')[0].Trim();
                    var displayName = r.DisplayName ?? name;

                    var lat = ParseDouble(r.Lat);
                    var lon = ParseDouble(r.Lon);

                    if (lat is null || lon is null) return null;

                    return new CitySuggestionDto(
                        Name: name,
                        DisplayName: displayName,
                        Lat: lat.Value,
                        Lon: lon.Value,
                        OsmId: r.OsmId,
                        OsmType: r.OsmType,
                        PlaceId: r.PlaceId
                    );
                })
                .Where(x => x != null)
                .DistinctBy(x => x!.DisplayName)
                .Take(limit)
                .Select(x => x!)
                .ToList();

            return results;
        }

        public async Task<ReverseGeocodeDto?> ReverseGeocodeAsync(double lat, double lon, CancellationToken ct = default)
        {
            var res = await _client.ReverseAsync(lat, lon, ct);
            if (res == null) return null;

            var outLat = ParseDouble(res.Lat) ?? lat;
            var outLon = ParseDouble(res.Lon) ?? lon;

            return new ReverseGeocodeDto(
                DisplayName: res.DisplayName ?? "",
                City: res.Address?.City,
                Town: res.Address?.Town,
                Village: res.Address?.Village,
                Municipality: res.Address?.Municipality,
                County: res.Address?.County,
                State: res.Address?.State,
                Country: res.Address?.Country,
                Postcode: res.Address?.Postcode,
                Lat: outLat,
                Lon: outLon
            );
        }

        private static double? ParseDouble(string? s)
        {
            if (string.IsNullOrWhiteSpace(s)) return null;
            return double.TryParse(s, NumberStyles.Any, CultureInfo.InvariantCulture, out var v) ? v : null;
        }
    }
}