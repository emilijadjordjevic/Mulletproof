using MulletProof.ByStudents4Students.Application.DTOs.Image;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IProfileImageService
    {
        Task<ProfileImageValidationResultDto> ValidateAsync(
            byte[] imageBytes,
            string contentType,
            CancellationToken cancellationToken);
    }
}
