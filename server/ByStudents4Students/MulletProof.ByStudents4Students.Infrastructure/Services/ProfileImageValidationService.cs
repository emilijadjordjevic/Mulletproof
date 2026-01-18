using MulletProof.ByStudents4Students.Application.DTOs.Image;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Domain.Entities.Image;
using System.Net.Http.Headers;
using System.Net.Http.Json;

namespace MulletProof.ByStudents4Students.Infrastructure.Services
{
    public sealed class ProfileImageValidationService : IProfileImageValidationService
    {
        private readonly HttpClient _httpClient;

        public ProfileImageValidationService(HttpClient httpClient)
        {
            _httpClient = httpClient;
        }

        public async Task<ProfileImageValidationResultDto> ValidateAsync(ProfileImageValidationRequestDto request, CancellationToken cancellationToken = default)
        {
            using var content = new MultipartFormDataContent();

            var imageContent = new ByteArrayContent(request.ImageBytes);
            imageContent.Headers.ContentType =
                new MediaTypeHeaderValue(request.ContentType);

            content.Add(imageContent, "file", "profile.jpg");

            var response = await _httpClient.PostAsync(
                "/validate-profile-image",
                content,
                cancellationToken);

            response.EnsureSuccessStatusCode();

            var cvResponse =
                await response.Content.ReadFromJsonAsync<CvServiceResponse>(
                    cancellationToken: cancellationToken);

            return new ProfileImageValidationResultDto
            {
                IsValid = cvResponse!.IsValid,
                RejectionReasons = cvResponse.RejectionReasons
                    .Select(MapReason)
                    .ToList(),
                BlurScore = cvResponse.Metrics.BlurScore,
                FacesDetected = cvResponse.Metrics.FacesDetected
            };
        }

        private static ProfileImageRejectionReason MapReason(string reason) =>
            reason switch
            {
                "IMAGE_BLURRY" => ProfileImageRejectionReason.ImageBlurry,
                "NO_FACE_DETECTED" => ProfileImageRejectionReason.NoFaceDetected,
                "MULTIPLE_FACES_DETECTED" => ProfileImageRejectionReason.MultipleFacesDetected,
                "FACE_TOO_SMALL" => ProfileImageRejectionReason.FaceTooSmall,
                _ => throw new ArgumentOutOfRangeException(nameof(reason))
            };

        private sealed class CvServiceResponse
        {
            public bool IsValid { get; set; }
            public string[] RejectionReasons { get; set; } = [];
            public Metrics Metrics { get; set; } = default!;
        }

        private sealed class Metrics
        {
            public double BlurScore { get; set; }
            public int FacesDetected { get; set; }
        }
    }
}
