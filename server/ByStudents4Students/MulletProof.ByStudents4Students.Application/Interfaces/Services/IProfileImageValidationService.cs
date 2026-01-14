using MulletProof.ByStudents4Students.Application.DTOs.Image;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IProfileImageValidationService
    {
        Task<ProfileImageValidationResultDto> ValidateAsync(ProfileImageValidationRequestDto request, CancellationToken cancellationToken = default);
    }
}
