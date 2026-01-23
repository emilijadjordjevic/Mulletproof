using MulletProof.ByStudents4Students.Domain.Entities.Users.Enum;

namespace MulletProof.ByStudents4Students.Application.DTOs.Location
{
    public record UpdateMyLocationRequest(
        double Lat,
        double Lon,
        double? AccuracyMeters,
        UserLocationSource Source,
        bool IsVisible
    );
}