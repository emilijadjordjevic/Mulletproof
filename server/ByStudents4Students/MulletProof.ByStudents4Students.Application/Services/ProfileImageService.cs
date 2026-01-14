using MulletProof.ByStudents4Students.Application.DTOs.Image;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public sealed class ProfileImageService : IProfileImageService
    {
        private readonly IProfileImageValidationService _cvService;

        public ProfileImageService(IProfileImageValidationService cvService)
        {
            _cvService = cvService;
        }

        public async Task<ProfileImageValidationResultDto> ValidateAsync(byte[] imageBytes, string contentType, CancellationToken cancellationToken)
        {
            return await _cvService.ValidateAsync(
                new ProfileImageValidationRequestDto
                {
                    ImageBytes = imageBytes,
                    ContentType = contentType
                },
                cancellationToken);
        }
    }
}
