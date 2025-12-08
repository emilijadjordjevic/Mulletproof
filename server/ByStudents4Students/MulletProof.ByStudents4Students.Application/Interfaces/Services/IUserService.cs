using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserService
    {
        Task CompleteProfileAsync(CompleteProfileDto dto, Guid id);
        Task UploadAvatarAsync(Guid userId, Stream fileStream, string fileName);
        Task<UserDto> GetMeAsync(Guid userId);
        Task UpdateGender(Guid userId, UpdateGenderDto dto);
    }
}