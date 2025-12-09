using MulletProof.ByStudents4Students.Application.Mapping;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Services;
using MulletProof.ByStudents4Students.Common.Config;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories;
using Microsoft.EntityFrameworkCore;

var builder = WebApplication.CreateBuilder(args);

builder.Configuration.ConfigurationSetup();
builder.Services.AddControllers();
builder.Services.AddControllersWithViews();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen();

builder.Services.AddDbContext<ApplicationDbContext>(options =>
    options.UseNpgsql(ConfigProvider.ConnectionString));

builder.Services.AddScoped<IUserRepository, UserRepository>();
builder.Services.AddScoped<ICategoryRepository, CategoryRepository>();
builder.Services.AddScoped<IFacultyRepository, FacultyRepository>();
builder.Services.AddScoped<IVerificationRepository, VerificationRepository>();

builder.Services.AddScoped<IUserService, UserService>();
builder.Services.AddScoped<IImageService, ImageService>();
builder.Services.AddScoped<ICategoryService, CategoryService>();
builder.Services.AddScoped<IEmailService, EmailService>();
builder.Services.AddScoped<IFacultyUniversityService, UniversityFacultyService>();
builder.Services.AddScoped<IAuthService, AuthService>(); builder.Services.AddScoped<IImageService, ImageService>();

builder.Services.AddScoped<IEmailSender, SmtpEmailSender>();

builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowConfiguredOrigins", policy =>
    {
        policy.WithOrigins(ConfigProvider.AllowUrls)
              .AllowAnyHeader()
              .AllowAnyMethod();
    });
});

builder.Services.AddAutoMapper(cfg =>
{
    cfg.AddProfile<AuthMappingProfile>();
    cfg.AddProfile<CategoryMappingProfile>();
    cfg.AddProfile<FacultyUniversityProfile>();
    cfg.AddProfile<UserMappingProfile>();
});
var app = builder.Build();

if (app.Environment.IsDevelopment())
{
    app.UseSwagger();
    app.UseSwaggerUI();
}

app.UseHttpsRedirection();
app.UseStaticFiles();

app.UseMiddleware<MulletProof.ByStudents4Students.API.Middleware.ErrorHandlingMiddleware>();

app.UseAuthorization();

app.MapControllers();

app.UseStaticFiles();

app.Run();