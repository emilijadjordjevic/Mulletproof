namespace MulletProof.ByStudents4Students.Application.DTOs.Geo
{
    public sealed record ReverseGeocodeDto(
        string DisplayName,
        string? City,
        string? Town,
        string? Village,
        string? Municipality,
        string? County,
        string? State,
        string? Country,
        string? Postcode,
        double Lat,
        double Lon
    );
}