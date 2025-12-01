using MulletProof.ByStudents4Students.Application.DTOs.Auth;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IAuthService
    {
        Task<AuthResponse> LoginAsync(LoginDto loginDto);
        Task<AuthResponse> RegisterAsync(RegisterDto registerDto);
    }
}