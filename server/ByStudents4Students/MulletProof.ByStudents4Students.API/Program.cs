using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Http.Features;
using Microsoft.EntityFrameworkCore;
using Microsoft.IdentityModel.Tokens;
using Microsoft.OpenApi.Models;
using MullerProof.ByStudents4Students.Hubs.Hubs;
using MullerProof.ByStudents4Students.Hubs.Service;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.ExternalSystems.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories.Notifications;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Notifications;
using MulletProof.ByStudents4Students.Application.Mapping;
using MulletProof.ByStudents4Students.Application.Services;
using MulletProof.ByStudents4Students.Application.Services.Chats;
using MulletProof.ByStudents4Students.Application.Services.ExternalSystems.Geo;
using MulletProof.ByStudents4Students.Application.Services.Meetings;
using MulletProof.ByStudents4Students.Application.Services.Notifications;
using MulletProof.ByStudents4Students.Common.Config;
using MulletProof.ByStudents4Students.Common.Registry;
using MulletProof.ByStudents4Students.Infrastructure.Data.Context;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Chats;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Chats;
using MulletProof.ByStudents4Students.Application.Services.Chats;
using MullerProof.ByStudents4Students.Hubs.Service;
using MulletProof.ByStudents4Students.Common.Registry;
using MullerProof.ByStudents4Students.Hubs.Hubs;
using MulletProof.ByStudents4Students.Infrastructure;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.ExternalSystems.Geo;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Meetings;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.Notifications;
using MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.ExternalSystems.Firebase;
using System.Text;
using System.Text.Json.Serialization;

var builder = WebApplication.CreateBuilder(args);

builder.Configuration.ConfigurationSetup();
builder.Services.AddControllers()
    .AddJsonOptions(options =>
    {
        options.JsonSerializerOptions.Converters.Add(new JsonStringEnumConverter());
    });
builder.Services.AddControllersWithViews();
builder.Services.AddEndpointsApiExplorer();
builder.Services.AddSwaggerGen(c =>
{
    c.SwaggerDoc("v1", new OpenApiInfo
    {
        Title = "MulletProof.ByStudents4Students.API",
        Version = "v1"
    });

    var jwtSecurityScheme = new OpenApiSecurityScheme
    {
        Scheme = "bearer",
        BearerFormat = "JWT",
        Name = "Authorization",
        In = ParameterLocation.Header,
        Type = SecuritySchemeType.Http,
        Description = "Put **only** your JWT token here (no 'Bearer ' prefix).",

        Reference = new OpenApiReference
        {
            Id = JwtBearerDefaults.AuthenticationScheme,
            Type = ReferenceType.SecurityScheme
        }
    };

    c.AddSecurityDefinition(jwtSecurityScheme.Reference.Id, jwtSecurityScheme);

    c.AddSecurityRequirement(new OpenApiSecurityRequirement
    {
        { jwtSecurityScheme, Array.Empty<string>() }
    });
});

builder.Services.AddHttpClient<NominatimClient>(http =>
{
    http.BaseAddress = new Uri("https://nominatim.openstreetmap.org/");
    http.Timeout = TimeSpan.FromSeconds(10);

    http.DefaultRequestHeaders.UserAgent.ParseAdd(
        "BS4S/1.0 (contact: mulletproof68@gmail.com)"
    );

    http.DefaultRequestHeaders.AcceptLanguage.Clear();
    http.DefaultRequestHeaders.AcceptLanguage.ParseAdd("en");
});

builder.Services.AddDbContext<ApplicationDbContext>(options =>
    options.UseNpgsql(ConfigProvider.ConnectionString));

builder.Services.AddHttpContextAccessor();
builder.Services.AddScoped<IUserContext, UserContext>();
builder.Services.AddScoped<IStudySelectionService, StudySelectionService>();
builder.Services.AddScoped<IStudyYearRepository, StudyYearRepository>();
builder.Services.AddScoped<IStudyProgramRepository, StudyProgramRepository>();
builder.Services.AddScoped<IUserRepository, UserRepository>();
builder.Services.AddScoped<ICategoryRepository, CategoryRepository>();
builder.Services.AddScoped<IFacultyRepository, FacultyRepository>();
builder.Services.AddScoped<IVerificationRepository, VerificationRepository>();
builder.Services.AddScoped<IChatInviteRepository, ChatInviteRepository>();
builder.Services.AddScoped<IChatRepository, ChatRepository>();
builder.Services.AddScoped<IChatMemberRepository, ChatMemberRepository>();
builder.Services.AddScoped<IChatMessageRepository, ChatMessageRepository>();
builder.Services.AddScoped<IMeetingRepository, MeetingRepository>();
builder.Services.AddScoped<IMeetingInvitationRepository, MeetingInvitationRepository>();
builder.Services.AddScoped<IMeetingParticipantRepository, MeetingParticipantRepository>();
builder.Services.AddScoped<IGeoProvider, NominatimGeoProvider>();
builder.Services.AddScoped<INotificationRepository, NotificationRepository>();
builder.Services.AddScoped<IMeetingJoinRequestRepository, MeetingJoinRequestRepository>();
builder.Services.AddScoped<IPasswordResetTokenRepository, PasswordResetTokenRepository>();
builder.Services.AddScoped<IFcmPushNotificationsService, FcmPushNotificationService>();

builder.Services.AddScoped<IUserSearchRepository, UserSearchRepository>();
builder.Services.AddScoped<IEventRepository, EventRepository>();
builder.Services.AddScoped<IUserEventRepository, UserEventRepository>();
builder.Services.AddScoped<IUserRelationshipRepository, UserRelationshipRepository>();
builder.Services.AddScoped<IUserSearchRepository, UserSearchRepository>();
builder.Services.AddScoped<IUserActivityRepository, UserActivityRepository>();
builder.Services.AddScoped<IUserReportRepository, UserReportRepository>();
builder.Services.AddScoped<IFcmTokenRepository, FcmTokenRepository>();
builder.Services.AddScoped<IMeetingUserReviewRepository, MeetingUserReviewRepository>();

builder.Services.AddScoped<IUserService, UserService>();
builder.Services.AddScoped<IUserRecommendationService, UserRecommendationService>();
builder.Services.AddScoped<IUserSearchService, UserSearchService>();
builder.Services.AddScoped<IImageService, ImageService>();
builder.Services.AddScoped<ICategoryService, CategoryService>();
builder.Services.AddScoped<IEmailService, EmailService>();
builder.Services.AddScoped<IUserService, UserService>();
builder.Services.AddScoped<IFacultyUniversityService, UniversityFacultyService>();
builder.Services.AddScoped<IAuthService, AuthService>();
builder.Services.AddScoped<IImageService, ImageService>();
builder.Services.AddScoped<IChatService, ChatService>();
builder.Services.AddScoped<IGeoService, GeoService>();
builder.Services.AddScoped<IRealtimeNotifier, SignalRNotifier>();
builder.Services.AddScoped<IEventService, EventService>();
builder.Services.AddScoped<IUserEventService, UserEventService>();
builder.Services.AddScoped<IUserRecommendationService, UserRecommendationService>();
builder.Services.AddScoped<IUserRelationshipService, UserRelationshipService>();
builder.Services.AddScoped<IUserSearchService, UserSearchService>();
builder.Services.AddScoped<IMeetingService, MeetingService>();
builder.Services.AddScoped<IMeetingInviteService, MeetingInviteService>();
builder.Services.AddScoped<INotificationService, NotificationService>();
builder.Services.AddScoped<IUniversityRepository, UniversityRepository>();
builder.Services.AddScoped<IUserActivityService, UserActivityService>();
builder.Services.AddScoped<IUserReportService, UserReportService>();
builder.Services.AddScoped<IProfileImageService, ProfileImageService>();
builder.Services.AddScoped<IMeetingUserReviewService, MeetingUserReviewService>();


builder.Services.AddInfrastructure(builder.Configuration);
builder.Services.AddScoped<IMeetingJoinRequestService, MeetingJoinRequestService>();

builder.Services.AddScoped<IEmailSender, SmtpEmailSender>();
builder.Services.AddSignalR();

builder.Services.AddSingleton<IConnectionRegistry, ConnectionRegistry>();

//builder.Services.AddScoped<IRealtimeNotifier, SignalRNotifier>();

builder.Services.AddHttpContextAccessor();
builder.Services.AddScoped<IUserContext, UserContext>();

builder.Services.Configure<FormOptions>(o =>
{
    o.MultipartBodyLengthLimit = 200 * 1024 * 1024;
});

builder.Services.AddCors(options =>
{
    options.AddPolicy("AllowConfiguredOrigins", policy =>
    {
        policy.WithOrigins(ConfigProvider.AllowUrls)
              .AllowAnyOrigin()
              .AllowAnyHeader()
              .AllowAnyMethod();
    });
});

builder.Services.AddAutoMapper(cfg =>
{
    cfg.AddProfile<AuthMappingProfile>();
    cfg.AddProfile<CategoryMappingProfile>();
    cfg.AddProfile<UserMappingProfile>();
    cfg.AddProfile<FacultyUniversityProfile>();
    cfg.AddProfile<UserMappingProfile>();
    cfg.AddProfile<SearchMappingProfile>();
    cfg.AddProfile<EventProfile>();
});


builder.Services.AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
    .AddJwtBearer(options =>
    {
        options.TokenValidationParameters = new TokenValidationParameters
        {
            ValidateIssuer = false,
            ValidateAudience = false,
            ValidateIssuerSigningKey = true,
            IssuerSigningKey = new SymmetricSecurityKey(
                Encoding.UTF8.GetBytes(ConfigProvider.JwtKey)
            )
        };
    });

var app = builder.Build();

using (var scope = app.Services.CreateScope())
{
    var logger = scope.ServiceProvider.GetRequiredService<ILogger<Program>>();
    var configuration = scope.ServiceProvider.GetRequiredService<IConfiguration>();

    FirebaseInitializer.Initialize(configuration, logger);
}

//if (app.Environment.IsDevelopment())
//{
//    //app.UseDeveloperExceptionPage();
//    app.UseSwagger();
//    app.UseSwaggerUI();
//}
//else
//{
//    app.UseExceptionHandler("/error");
//}

//app.UseHttpsRedirection();
app.UseSwagger();
app.UseSwaggerUI();
app.UseStaticFiles();
app.UseDefaultFiles();
app.MapHub<ChatHub>("/hubs/chat");
app.UseRouting();


//app.UseMiddleware<MulletProof.ByStudents4Students.API.Middleware.ErrorHandlingMiddleware>();

app.UseAuthentication();
app.UseAuthorization();

app.MapControllers();

//app.UseStaticFiles();

app.Run();