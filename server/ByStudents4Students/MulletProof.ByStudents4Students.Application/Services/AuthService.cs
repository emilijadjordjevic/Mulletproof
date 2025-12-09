using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.University;
using MulletProof.ByStudents4Students.Domain.Entities.User;

public class AuthService : IAuthService
{
    private readonly IUserRepository _userRepo;
    private readonly IVerificationRepository _verificationRepo;
    private readonly IEmailService _emailService;
    private readonly IImageService _imageService;
    private readonly IFacultyUniversityService _facultyService;

    public AuthService(
        IUserRepository userRepo,
        IVerificationRepository verificationRepo,
        IEmailService emailService,
        IImageService imageService,
        IFacultyUniversityService facultyService)
    {
        _userRepo = userRepo;
        _verificationRepo = verificationRepo;
        _emailService = emailService;
        _imageService = imageService;
        _facultyService = facultyService;
    }

    public async Task StartRegistrationAsync(string email)
    {
        email = email.Trim().ToLowerInvariant();

        if (!email.EndsWith("@pmf.kg.ac.rs"))
            throw new BadRequestException("Only @pmf.kg.ac.rs emails are allowed.");

        if (await _userRepo.EmailExistsAsync(email))
            throw new BadRequestException("Email already registered.");

        //var user = new User
        //{
        //    Email = email,
        //    EmailConfirmed = false,
        //    CreatedAt = DateTime.UtcNow,
        //};

        //await _userRepo.AddAsync(user);

        await _emailService.SendVerificationEmailAsync(email);
    }

    public async Task ResendVerificationAsync(string email)
    {
        email = email.Trim().ToLowerInvariant();

        var user = await _userRepo.GetByEmailAsync(email);
        if (user != null && user.EmailConfirmed)
            return; 

        await _emailService.SendVerificationEmailAsync(email);
    }

    public async Task VerifyEmailAsync(VerificationDto dto)
    {
        var email = dto.Email.Trim().ToLowerInvariant();
        var isValid = await _emailService.VerifyEmailAsync(dto.Token);

        if (!isValid)
            throw new UnauthorizedException("Invalid or expired verification link.");

        var user = await _userRepo.GetByEmailAsync(email);
        if (user == null)
        {
            user = new User { Email = email, EmailConfirmed = true, CreatedAt = DateTime.UtcNow };
            await _userRepo.AddAsync(user); 
        }
        else if (!user.EmailConfirmed)
        {
            user.EmailConfirmed = true;
            await _userRepo.UpdateAsync(user);
        }
    }

    public async Task<LoginResponse> SetPasswordAsync(LoginDto dto)
    {
        var email = dto.Email.Trim().ToLowerInvariant();
        var user = await _userRepo.GetByEmailAsync(email)
                   ?? throw new NotFoundException("User not found.");

        if (!user.EmailConfirmed)
            throw new UnauthorizedException("Please verify your email first.");

        if (!string.IsNullOrEmpty(user.PasswordHash))
            throw new BadRequestException("Password already set.");

        var token = TokenHelper.CreateToken(user);

        user.PasswordHash = PasswordHelper.HashPassword(dto.Password);
        await _userRepo.UpdateAsync(user);

        return new LoginResponse
        {
            Jwt = token
        };
    }

    public async Task CompleteProfileAsync(CompleteProfileDto dto, Guid userId)
    {
        var user = await _userRepo.GetByIdAsync(userId)
                   ?? throw new NotFoundException("User not found.");

        if (string.IsNullOrEmpty(user.PasswordHash))
            throw new BadRequestException("Please set your password first.");

        user.FirstName = dto.FirstName.Trim();
        user.LastName = dto.LastName.Trim();
        user.City = dto.City.Trim();
        user.StudyYearId = dto.StudyYearId;

        await _userRepo.UpdateAsync(user);
    }

    public async Task<string> UploadProfilePictureAsync(string email, IFormFile image)
    {
        var user = await _userRepo.GetByEmailAsync(email)
                   ?? throw new NotFoundException("User not found.");

        if (string.IsNullOrEmpty(user.FirstName))
            throw new BadRequestException("Please complete your profile first.");

        var url = await _imageService.UploadImageAsync(image);
        user.ProfileImageUrl = url;

        await _userRepo.UpdateAsync(user);
        return url;
    }

    public async Task<AuthResponse> LoginAsync(LoginDto dto)
    {
        var email = dto.Email.Trim().ToLowerInvariant();
        var user = await _userRepo.GetByEmailAsync(email)
                   ?? throw new UnauthorizedException("Invalid email or password.");

        if (!PasswordHelper.VerifyPassword(dto.Password, user.PasswordHash))
            throw new UnauthorizedException("Invalid email or password.");


        var token = TokenHelper.CreateToken(user);

        return new AuthResponse
        {
            UserId = user.Id,
            Email = user.Email,
            Token = token,
            FirstName = user.FirstName ?? "",
            LastName = user.LastName ?? "",
            PictureUrl = user.ProfileImageUrl ?? ""
        };
    }

    public async Task<UniversityFacultyDto> GetUniversityAndFaculty(string email)
    {
        var domain = email.Split('@').Last().Trim().ToLowerInvariant();

        var response = await _facultyService.GetUniversityAndFaculty(domain);

        return response;
    }
}