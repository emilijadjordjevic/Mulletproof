using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services
{
    public interface IUserService
    {
        Task CompleteProfileAsync(CompleteProfileDto dto, Guid id);
        Task<string> UploadAvatarAsync(Guid userId, IFormFile file);
        Task<UserDto> GetMeAsync(Guid userId);
        Task<IEnumerable<UserProfileDto>> GetAllExceptAsync(Guid excludedUserId);
        Task<IEnumerable<UserProfileDto>> GetFilteredUsersAsync(Guid excludedUserId, string? city, Guid? universityId);
        Task UpdateGender(Guid userId, UpdateGenderDto dto);
        Task<IEnumerable<OptionDto>> GetUserOptionsAsync(Guid userId);
        Task AddUserOptionAsync(UserOption userOption);
        Task RemoveUserOption(UserOption userOption);
        Task ReplaceUserOptionsAsync(Guid userId, List<int> optionIds);
        Task<UserProfileDto> GetUserProfileAsync(Guid userId);
        Task UpdateUserProfileAsync(Guid userId, UpdateUserProfileDto dto);
        Task<List<int>> GetUserOptionIdsAsync(Guid userId);
        Task ChangePasswordAsync(Guid userId, ChangePasswordDto dto);
        Task DeleteUserAsync(Guid userId, CancellationToken ct = default);
        Task<List<UserProfileDto>> SearchUsersByQueryAsync(Guid currentUserId, UserQuerySearchRequest req, CancellationToken ct);
        Task<UserStatusDto> GetStatusAsync(Guid userId);
        Task ChangeStatusAsync(Guid userId, UserStatus userStatus);
        Task<int> GetMeetingCountAsync(Guid userId, CancellationToken ct);
        Task SetPresenceAsync(Guid userId, bool isOnline, CancellationToken ct);
    }
}