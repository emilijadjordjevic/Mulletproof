using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.University;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IAuthService
    {
        Task StartRegistrationAsync(string email);
        Task VerifyEmailAsync(VerificationDto dto);
        Task ResendVerificationAsync(string email);
        Task<LoginResponse> SetPasswordAsync(LoginDto dto);
        Task<LoginResponse> LoginAsync(LoginDto dto);
        Task<string> UploadProfilePictureAsync(string email, IFormFile image);
        Task CompleteProfileAsync(CompleteProfileDto dto, Guid userId);
        public Task<UniversityFacultyDto> GetUniversityAndFaculty(string email);

        public Task<bool> IsPasswordResetTokenValidAsync(string rawToken);

        Task RequestPasswordResetAsync(string email);
        Task ResetPasswordAsync(PasswordResetConfirmDto dto);
    }
}