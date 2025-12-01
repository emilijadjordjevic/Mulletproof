using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using AutoMapper;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.Application.Services
{
    public class AuthService : IAuthService
    {
        private readonly IUserRepository _userRepository;
        private readonly IImageService _imageService;
        private readonly IMapper _mapper;

        public AuthService(IUserRepository userRepository, IImageService imageService, IMapper mapper)
        {
            _userRepository = userRepository;
            _imageService = imageService;
            _mapper = mapper;
        }
        public async Task<AuthResponse> LoginAsync(LoginDto loginDto)
        {
            var user = await _userRepository.GetByEmailAsync(loginDto.Email);
            if (user == null)
                throw new Exception("Email is not recignised in database");

            if (!PasswordHelper.VerifyPassword(loginDto.Password, user.PasswordHash))
                throw new Exception("Incorrect password");

            var token = TokenHelper.CreateToken(user);

            var response = _mapper.Map<User, AuthResponse>(user);
            response.Token = token;

            return response;
        }

        public async Task<AuthResponse> RegisterAsync(RegisterDto registerDto)
        {
            if (await _userRepository.EmailExistsAsync(registerDto.Email))
                throw new Exception("Email already registered");

            if (await _userRepository.UsernameExistsAsync(registerDto.Username))
                throw new Exception("Username already taken");

            string? profileImageUrl = null;
            if (registerDto.ProfileImage != null)
            {
                profileImageUrl = await _imageService.UploadImageAsync(registerDto.ProfileImage);
            }

            var user = _mapper.Map<RegisterDto, User>(registerDto);
            user.PasswordHash = PasswordHelper.HashPassword(registerDto.Password);
            user.ProfileImageUrl = profileImageUrl;
            user.CreatedAt = DateTime.UtcNow;

            await _userRepository.CreateAsync(user);

            var token = TokenHelper.CreateToken(user);
            var response = _mapper.Map<User, AuthResponse>(user);
            response.Token = token;
            return response;
        }
    }
}