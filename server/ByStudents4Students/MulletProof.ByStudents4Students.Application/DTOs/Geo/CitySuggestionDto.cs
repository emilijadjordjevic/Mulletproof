namespace MulletProof.ByStudents4Students.Application.DTOs.Geo
{
    public sealed record CitySuggestionDto(
    string Name,
        string DisplayName,
        double Lat,
        double Lon,
        long? OsmId,
        string? OsmType,
        long? PlaceId
    );
}