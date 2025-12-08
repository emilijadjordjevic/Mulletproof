using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserService
    {
        Task CompleteProfileAsync(CompleteProfileDto dto, Guid id);
        Task<string> UploadAvatarAsync(Guid userId, IFormFile file);
        Task<UserDto> GetMeAsync(Guid userId);
        Task UpdateGender(Guid userId, UpdateGenderDto dto);
    }
}