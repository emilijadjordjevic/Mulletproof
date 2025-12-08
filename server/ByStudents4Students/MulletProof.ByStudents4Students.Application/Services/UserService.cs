using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _userRepo;
        private readonly IImageService _imageService;

        public UserService(IUserRepository userRepo, IImageService imageService)
        {
            _userRepo = userRepo;
            _imageService = imageService;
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

            return new UserDto
            {
                Id = Guid.NewGuid(),
                Email = u.Email,
                FirstName = u.FirstName,
                ProfileImageUrl = u.ProfileImageUrl
            };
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
    }
}