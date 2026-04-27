namespace MulletProof.ByStudents4Students.Application.DTOs.Location
{
    public record NearbyUserDto(
        Guid Id,
        string? FirstName,
        string? LastName,
        string? ProfileImageUrl,
        string? City,
        string? FacultyName,
        double Lat,
        double Lon,
        double DistanceMeters
    );
}