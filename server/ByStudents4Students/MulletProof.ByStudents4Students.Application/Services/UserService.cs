using AutoMapper;
using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.Other;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class UserService : IUserService
    {
        private readonly IUserRepository _userRepo;
        private readonly IImageService _imageService;
        private readonly IMapper _mapper;

        public UserService(IUserRepository userRepo, IImageService imageService, IMapper mapper)
        {
            _userRepo = userRepo;
            _imageService = imageService;
            _mapper = mapper;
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
    }
}