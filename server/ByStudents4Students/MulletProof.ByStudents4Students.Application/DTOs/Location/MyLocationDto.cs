namespace MulletProof.ByStudents4Students.Application.DTOs.Location
{
    public record MyLocationDto(
        double? Lat,
        double? Lon,
        double? AccuracyMeters,
        string? Source,
        DateTimeOffset? UpdatedAt,
        bool IsVisible
    );
}