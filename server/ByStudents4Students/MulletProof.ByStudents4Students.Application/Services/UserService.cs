using AutoMapper;
using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _userRepo;
        private readonly IStudySelectionService _studySelection;
        private readonly IImageService _imageService;
        private readonly IMapper _mapper;
        private readonly IMeetingService _meetingService;

        public UserService(IUserRepository userRepo, IImageService imageService, IMapper mapper, IStudySelectionService studySelectionService, IMeetingService meetingService)
        {
            _userRepo = userRepo;
            _imageService = imageService;
            _mapper = mapper;
            _studySelection = studySelectionService;
            _meetingService = meetingService;
        }
        public async Task CompleteProfileAsync(CompleteProfileDto dto, Guid userId)
        {
            var user = await _userRepo.GetByIdAsync(userId) ?? throw new KeyNotFoundException("User not found");
            //if (!user.EmailConfirmed) throw new InvalidOperationException("Email must be confirmed before completing profile");

            user.FirstName = dto.FirstName;
            user.LastName = dto.LastName;


            await _userRepo.UpdateAsync(user);
        }

        public async Task<UserDto> GetMeAsync(Guid userId)
        {
            var u = await _userRepo.GetByIdAsync(userId);
            if (u == null) throw new NotFoundException("User not found");

            var res = _mapper.Map<UserDto>(u);

            return res;
        }

        public async Task<IEnumerable<UserProfileDto>> GetAllExceptAsync(Guid excludedUserId)
        {   
            var users = await _userRepo.GetAllExceptAsync(excludedUserId);

            return users.Select(u => _mapper.Map<UserProfileDto>(u));
        }

        public async Task<IEnumerable<UserProfileDto>> GetFilteredUsersAsync(Guid excludedUserId, string? city, Guid? universityId)
        {
            var users = await _userRepo.GetFilteredAsync(excludedUserId, city, universityId);
            return users.Select(u => _mapper.Map<UserProfileDto>(u));
        }

        public async Task UpdateGender(Guid userId, UpdateGenderDto dto)
        {
            var user = await _userRepo.GetByIdAsync(userId);

            if (user == null)
            {
                throw new NotFoundException("User not found");
            }

            user.Gender = dto.Gender;

            await _userRepo.UpdateAsync(user);
        }

        public async Task<string> UploadAvatarAsync(Guid userId, IFormFile file)
        {
            if(file == null || file.Length == 0)
                throw new BadRequestException("No image uploaded.");

            var user = await _userRepo.GetByIdAsync(userId)
                       ?? throw new NotFoundException("User not found");

            if (!string.IsNullOrEmpty(user.ProfileImageUrl))
            {
                await _imageService.DeleteImageAsync(user.ProfileImageUrl);
            }

            var url = await _imageService.UploadImageAsync(file);
            user.ProfileImageUrl = url;

            await _userRepo.UpdateAsync(user);

            return url;
        }

        public async Task<IEnumerable<OptionDto>> GetUserOptionsAsync(Guid userId)
        {
            var options = await _userRepo.GetUserOptionsAsync(userId);
            
            return _mapper.Map<IEnumerable<OptionDto>>(options);
        }

        public async Task AddUserOptionAsync(UserOption userOption)
        {
            await _userRepo.AddUserOptionAsync(userOption);
        }

        public async Task RemoveUserOption(UserOption userOption)
        {
            await _userRepo.RemoveUserOptionAsync(userOption);
        }

        public async Task<UserProfileDto> GetUserProfileAsync(Guid userId)
        {
            var user = await _userRepo.GetByIdWithProfileRefsAsync(userId);
            return _mapper.Map<UserProfileDto>(user);
        }

        public async Task UpdateUserProfileAsync(Guid userId, UpdateUserProfileDto dto)
        {
            var user = await _userRepo.GetByIdAsync(userId)
               ?? throw new NotFoundException("User not found.");

            if (!string.IsNullOrWhiteSpace(dto.FirstName))
                user.FirstName = dto.FirstName.Trim();

            if (!string.IsNullOrWhiteSpace(dto.LastName))
                user.LastName = dto.LastName.Trim();

            if (dto.Gender.HasValue)
                user.Gender = dto.Gender.Value;

            if (dto.City != null) 
                user.City = dto.City.Trim();

            await _userRepo.UpdateAsync(user);

            if (dto.StudyProgramId.HasValue && dto.StudyProgramId.Value != Guid.Empty)
                await _studySelection.SelectStudyProgramAsync(userId, dto.StudyProgramId.Value);

            if (dto.StudyYearId.HasValue && dto.StudyYearId.Value != Guid.Empty)
                await _studySelection.SelectStudyYearAsync(userId, dto.StudyYearId.Value);
        }

        public async Task ReplaceUserOptionsAsync(Guid userId, List<int> optionIds)
        {
            var user = await _userRepo.GetByIdAsync(userId) ?? throw new NotFoundException("User not found");

            await _userRepo.ReplaceUserOptionsAsync(userId, optionIds);
        }

        public async Task<List<int>> GetUserOptionIdsAsync(Guid userId)
        {
            return await _userRepo.GetOptionIdsByUserIdAsync(userId);
        }

        public async Task ChangePasswordAsync(Guid userId, ChangePasswordDto dto)
        {
            if (dto == null)
                throw new BadRequestException("Payload is required.");

            if (string.IsNullOrWhiteSpace(dto.CurrentPassword))
                throw new BadRequestException("CurrentPassword is required.");

            if (string.IsNullOrWhiteSpace(dto.NewPassword))
                throw new BadRequestException("NewPassword is required.");

            if (dto.CurrentPassword == dto.NewPassword)
                throw new BadRequestException("New password must be different from the current password.");

            var user = await _userRepo.GetByIdAsync(userId)
                ?? throw new NotFoundException("User not found");

            var ok = PasswordHelper.VerifyPassword(dto.CurrentPassword, user.PasswordHash);
            if (!ok)
                throw new BadRequestException("Current password is incorrect.");

            user.PasswordHash = PasswordHelper.HashPassword(dto.NewPassword);

            await _userRepo.UpdatePasswordHashAsync(userId, user.PasswordHash);
        }

        public async Task DeleteUserAsync(Guid userId, CancellationToken ct = default)
        {
            var user = await _userRepo.GetByIdAsync(userId);
            if (user == null)
                throw new NotFoundException("User not found.");

            await _userRepo.DeleteAsync(user, ct);
        }

        public async Task<List<UserProfileDto>> SearchUsersByQueryAsync(Guid currentUserId, UserQuerySearchRequest req, CancellationToken ct)
        {
            var query = req.Query?.Trim();
            if (string.IsNullOrWhiteSpace(query))
                return new List<UserProfileDto>();

            var limit = Math.Clamp(req.Limit, 1, 50);

            var users = await _userRepo.SearchByFullNameAsync(currentUserId, query, limit, ct);

            return users.Select(u => new UserProfileDto {
                Id = u.Id,
                FirstName = u.FirstName,
                LastName = u.LastName,
                ProfileImageUrl = u.ProfileImageUrl,
                Gender = u.Gender,
                City = u.City,
                UniversityId = u.UniversityId,
                UniversityName = u.University?.Name ?? string.Empty,
                FacultyId = u.FacultyId,
                FacultyName = u.Faculty?.Name ?? string.Empty,
                StudyProgramId = u.StudyProgramId,
                StudyProgramName = u.StudyProgram?.Name ?? string.Empty,
                StudyYearId = u.StudyYearId,
                StudyYearCode = u.StudyYear?.Code ?? string.Empty
            }).ToList();
        }
        
        public async Task<UserStatusDto> GetStatusAsync(Guid userId)
        {
            return await _userRepo.GetStatusAsync(userId);
        }

        public async Task ChangeStatusAsync(Guid userId, UserStatus userStatus)
        {
            await _userRepo.ChangeStatusAsync(userId, userStatus);
        }

        public async Task<int> GetMeetingCountAsync(Guid userId, CancellationToken ct)
        {
            return await _meetingService.GetMeetingCountForUserAsync(userId, ct);
        }

        public async Task SetPresenceAsync(Guid userId, bool isOnline, CancellationToken ct)
        {
            if (isOnline)
                await _userRepo.SetPresenceOnlineAsync(userId, ct);
            else
                await _userRepo.SetPresenceOfflineAsync(userId, DateTimeOffset.UtcNow, ct);
        }
    }
}