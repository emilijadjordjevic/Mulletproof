using AutoMapper;
using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.DTOs.Auth;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Exceptions;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

public class AuthService : IAuthService
{
    private readonly IUserRepository _userRepo;
    private readonly IVerificationRepository _verificationRepo;
    private readonly IEmailService _emailService;
    private readonly IImageService _imageService;
    private readonly IFacultyUniversityService _facultyService;
    private readonly IPasswordResetTokenRepository _passwordResetRepo;
    IMapper _mapper;

    public AuthService(
        IUserRepository userRepo,
        IVerificationRepository verificationRepo,
        IEmailService emailService,
        IImageService imageService,
        IFacultyUniversityService facultyService,
        IPasswordResetTokenRepository passwordResetRepo,
        IMapper mapper)
    {
        _userRepo = userRepo;
        _verificationRepo = verificationRepo;
        _emailService = emailService;
        _imageService = imageService;
        _facultyService = facultyService;
        _passwordResetRepo = passwordResetRepo;
        _mapper = mapper;
    }

    public async Task StartRegistrationAsync(string email)
    {
        email = email.Trim().ToLowerInvariant();

        if (!email.EndsWith("@pmf.kg.ac.rs"))
            throw new BadRequestException("Only @pmf.kg.ac.rs emails are allowed.");

        if (await _userRepo.EmailExistsAsync(email))
            throw new BadRequestException("Email already registered.");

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

    public async Task<User> VerifyEmailAsync(VerificationDto dto)
    {
        var email = dto.Email.Trim().ToLowerInvariant();

        // 1. Proveri token
        var isValid = await _emailService.VerifyEmailAsync(dto.Token);

        // 2. Čak i ako token nije validan, proveri da li korisnik već postoji i da li je već potvrđen
        // Ovo rešava problem ako korisnik klikne dva puta na isti link
        var user = await _userRepo.GetByEmailAsync(email);

        if (!isValid && (user == null || !user.EmailConfirmed))
        {
            throw new UnauthorizedException("Invalid or expired verification link.");
        }

        // 3. Fakultet i univerzitet
        var uniFaculty = await _facultyService.GetUniversityAndFaculty(email);
        if (uniFaculty == null)
            throw new BadRequestException("Faculty/university not found for this email domain.");

        if (user == null)
        {
            user = new User
            {
                Email = email,
                EmailConfirmed = true,
                CreatedAt = DateTime.UtcNow,
                FacultyId = uniFaculty.FacultyId,
                UniversityId = uniFaculty.UniversityId
            };
            await _userRepo.AddAsync(user);
        }
        else
        {
            user.EmailConfirmed = true;
            user.FacultyId ??= uniFaculty.FacultyId;
            user.UniversityId ??= uniFaculty.UniversityId;
            await _userRepo.UpdateAsync(user);
        }

        return user;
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
        user.StudyProgramId = dto.StudyProgramId; // added
        user.StudyYearId = dto.StudyYearId;
        user.Status = UserStatus.AvailableForStudying;
        user.StatusUpdatedAt = DateTime.UtcNow;

        await _userRepo.UpdateAsync(user);
    }
    public async Task<bool> IsPasswordResetTokenValidAsync(string rawToken)
    {
        var hash = ResetTokenHelper.HashToken(rawToken);

        var record = await _passwordResetRepo.GetByTokenHashAsync(hash);
        if (record == null)
            return false;

        if (record.IsUsed)
            return false;

        if (record.ExpiresAt < DateTime.UtcNow)
            return false;

        return true;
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

    public async Task<LoginResponse> LoginAsync(LoginDto dto)
    {
        var email = dto.Email.Trim().ToLowerInvariant();
        var user = await _userRepo.GetByEmailAsync(email)
                   ?? throw new UnauthorizedException("Invalid email or password.");

        if (!PasswordHelper.VerifyPassword(dto.Password, user.PasswordHash))
            throw new UnauthorizedException("Invalid email or password.");


        var token = TokenHelper.CreateToken(user);

        //var res = _mapper.Map<AuthResponse>(user);
        var res = new LoginResponse
        {
            Jwt = token
        };

        return res;
    }

    public async Task<UniversityFacultyDto> GetUniversityAndFaculty(string email)
    {
        var domain = email.Split('@').Last().Trim().ToLowerInvariant();

        var response = await _facultyService.GetUniversityAndFaculty(domain);

        return response;
    }

    public async Task RequestPasswordResetAsync(string email)
    {
        email = email.Trim().ToLowerInvariant();

        var user = await _userRepo.GetByEmailAsync(email);
        if (user == null)
            return;

        await _passwordResetRepo.InvalidateAllForUserAsync(user.Id);

        var rawToken = ResetTokenHelper.GenerateRawToken();
        var tokenHash = ResetTokenHelper.HashToken(rawToken);

        var resetToken = new PasswordResetToken
        {
            UserId = user.Id,
            TokenHash = tokenHash,
            ExpiresAt = DateTime.UtcNow.AddMinutes(30)
        };

        await _passwordResetRepo.AddAsync(resetToken);

        await _emailService.SendPasswordResetEmailAsync(user.Email, rawToken);
    }

    public async Task ResetPasswordAsync(PasswordResetConfirmDto dto)
    {
        var tokenHash = ResetTokenHelper.HashToken(dto.Token);

        var record = await _passwordResetRepo.GetByTokenHashAsync(tokenHash)
            ?? throw new UnauthorizedException("Invalid or expired token.");

        if (record.IsUsed || record.ExpiresAt < DateTime.UtcNow)
            throw new UnauthorizedException("Invalid or expired token.");

        var user = record.User;

        user.PasswordHash = PasswordHelper.HashPassword(dto.NewPassword);
        await _userRepo.UpdateAsync(user);

        record.IsUsed = true;
        await _passwordResetRepo.UpdateAsync(record);
    }
}