using MulletProof.ByStudents4Students.Application.DTOs.Geo;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Repositories.ExternalSystems.Geo
{
    public interface IGeoProvider
    {
        Task<IReadOnlyList<CitySuggestionDto>> SearchCitiesInSerbiaAsync(
        string query,
        int limit = 10,
        CancellationToken ct = default);

        Task<ReverseGeocodeDto?> ReverseGeocodeAsync(
        double lat,
        double lon,
        CancellationToken ct = default);
    }
}