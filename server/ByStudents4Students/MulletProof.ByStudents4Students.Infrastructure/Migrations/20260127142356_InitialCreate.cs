using System;
using Microsoft.EntityFrameworkCore.Migrations;
using Npgsql.EntityFrameworkCore.PostgreSQL.Metadata;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace MulletProof.ByStudents4Students.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class InitialCreate : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "categories",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "character varying(50)", maxLength: 50, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_categories", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "FcmTokens",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Token = table.Column<string>(type: "text", nullable: false),
                    DeviceId = table.Column<string>(type: "text", nullable: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    UpdatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    IsActive = table.Column<bool>(type: "boolean", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_FcmTokens", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "notifications",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    MeetingJoinRequestId = table.Column<Guid>(type: "uuid", nullable: true),
                    Type = table.Column<int>(type: "integer", nullable: false),
                    Title = table.Column<string>(type: "character varying(120)", maxLength: 120, nullable: false),
                    Body = table.Column<string>(type: "character varying(500)", maxLength: 500, nullable: false),
                    IsRead = table.Column<bool>(type: "boolean", nullable: false, defaultValue: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: true),
                    MeetingInviteId = table.Column<Guid>(type: "uuid", nullable: true),
                    ChatId = table.Column<Guid>(type: "uuid", nullable: true),
                    ChatMessageId = table.Column<Guid>(type: "uuid", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_notifications", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "universities",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Name = table.Column<string>(type: "text", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_universities", x => x.Id);
                });

            migrationBuilder.CreateTable(
                name: "options",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "character varying(100)", maxLength: 100, nullable: false),
                    ImageUrl = table.Column<string>(type: "text", nullable: false),
                    CategoryId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_options", x => x.Id);
                    table.ForeignKey(
                        name: "FK_options_categories_CategoryId",
                        column: x => x.CategoryId,
                        principalTable: "categories",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "faculties",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Name = table.Column<string>(type: "text", nullable: false),
                    EmailDomain = table.Column<string>(type: "text", nullable: false),
                    UniversityId = table.Column<Guid>(type: "uuid", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_faculties", x => x.Id);
                    table.ForeignKey(
                        name: "FK_faculties_universities_UniversityId",
                        column: x => x.UniversityId,
                        principalTable: "universities",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.CreateTable(
                name: "study_programs",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Name = table.Column<string>(type: "text", nullable: false),
                    FacultyId = table.Column<Guid>(type: "uuid", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_study_programs", x => x.Id);
                    table.ForeignKey(
                        name: "FK_study_programs_faculties_FacultyId",
                        column: x => x.FacultyId,
                        principalTable: "faculties",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.CreateTable(
                name: "study_years",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    StudyProgramId = table.Column<Guid>(type: "uuid", nullable: false),
                    Code = table.Column<string>(type: "character varying(20)", maxLength: 20, nullable: false),
                    YearNumber = table.Column<int>(type: "integer", nullable: false),
                    Level = table.Column<string>(type: "text", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_study_years", x => x.Id);
                    table.ForeignKey(
                        name: "FK_study_years_study_programs_StudyProgramId",
                        column: x => x.StudyProgramId,
                        principalTable: "study_programs",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "users",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    FirstName = table.Column<string>(type: "character varying(50)", maxLength: 50, nullable: true),
                    LastName = table.Column<string>(type: "character varying(50)", maxLength: 50, nullable: true),
                    Email = table.Column<string>(type: "character varying(255)", maxLength: 255, nullable: false),
                    Username = table.Column<string>(type: "character varying(100)", maxLength: 100, nullable: true),
                    PasswordHash = table.Column<string>(type: "text", nullable: true),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false, defaultValueSql: "NOW()"),
                    ProfileImageUrl = table.Column<string>(type: "character varying(500)", maxLength: 500, nullable: true),
                    EmailConfirmed = table.Column<bool>(type: "boolean", nullable: false, defaultValue: false),
                    Gender = table.Column<string>(type: "text", nullable: true),
                    City = table.Column<string>(type: "text", nullable: true),
                    UniversityId = table.Column<Guid>(type: "uuid", nullable: true),
                    FacultyId = table.Column<Guid>(type: "uuid", nullable: true),
                    StudyProgramId = table.Column<Guid>(type: "uuid", nullable: true),
                    StudyYearId = table.Column<Guid>(type: "uuid", nullable: true),
                    Status = table.Column<int>(type: "integer", nullable: false),
                    StatusUpdatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: true),
                    Latitude = table.Column<double>(type: "double precision", nullable: true),
                    Longitude = table.Column<double>(type: "double precision", nullable: true),
                    LocationAccuracyMeters = table.Column<double>(type: "double precision", nullable: true),
                    LocationSource = table.Column<int>(type: "integer", nullable: true),
                    LocationUpdatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    IsLocationVisible = table.Column<bool>(type: "boolean", nullable: false, defaultValue: false),
                    PresenceStatus = table.Column<int>(type: "integer", nullable: false, defaultValue: 0),
                    LastSeenAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    PresenceUpdatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_users", x => x.Id);
                    table.ForeignKey(
                        name: "FK_users_faculties_FacultyId",
                        column: x => x.FacultyId,
                        principalTable: "faculties",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_users_study_programs_StudyProgramId",
                        column: x => x.StudyProgramId,
                        principalTable: "study_programs",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_users_study_years_StudyYearId",
                        column: x => x.StudyYearId,
                        principalTable: "study_years",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_users_universities_UniversityId",
                        column: x => x.UniversityId,
                        principalTable: "universities",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                });

            migrationBuilder.CreateTable(
                name: "EmailVerificationTokens",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Token = table.Column<string>(type: "text", nullable: false),
                    Email = table.Column<string>(type: "text", nullable: false),
                    ExpiresAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    IsUsed = table.Column<bool>(type: "boolean", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_EmailVerificationTokens", x => x.Id);
                    table.ForeignKey(
                        name: "FK_EmailVerificationTokens_users_UserId",
                        column: x => x.UserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "events",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Title = table.Column<string>(type: "character varying(200)", maxLength: 200, nullable: false),
                    Description = table.Column<string>(type: "character varying(2000)", maxLength: 2000, nullable: true),
                    StartTime = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    EndTime = table.Column<DateTime>(type: "timestamp with time zone", nullable: true),
                    Location = table.Column<string>(type: "character varying(300)", maxLength: 300, nullable: true),
                    ImageUrl = table.Column<string>(type: "character varying(500)", maxLength: 500, nullable: true),
                    CreatedByUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    IsCanceled = table.Column<bool>(type: "boolean", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_events", x => x.Id);
                    table.ForeignKey(
                        name: "FK_events_users_CreatedByUserId",
                        column: x => x.CreatedByUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "meetings",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    OrganizerId = table.Column<Guid>(type: "uuid", nullable: false),
                    Title = table.Column<string>(type: "character varying(200)", maxLength: 200, nullable: false),
                    StartsAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    Location = table.Column<string>(type: "character varying(250)", maxLength: 250, nullable: false),
                    Description = table.Column<string>(type: "character varying(2000)", maxLength: 2000, nullable: true),
                    IsPublic = table.Column<bool>(type: "boolean", nullable: false),
                    ActivityTypeOptionId = table.Column<int>(type: "integer", nullable: false),
                    MaxParticipants = table.Column<int>(type: "integer", nullable: true),
                    IsOnline = table.Column<bool>(type: "boolean", nullable: false),
                    OnlineMeetingUrl = table.Column<string>(type: "text", nullable: true),
                    ImageUrl = table.Column<string>(type: "character varying(500)", maxLength: 500, nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_meetings", x => x.Id);
                    table.ForeignKey(
                        name: "FK_meetings_options_ActivityTypeOptionId",
                        column: x => x.ActivityTypeOptionId,
                        principalTable: "options",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                    table.ForeignKey(
                        name: "FK_meetings_users_OrganizerId",
                        column: x => x.OrganizerId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "password_reset_tokens",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    TokenHash = table.Column<string>(type: "text", nullable: false),
                    ExpiresAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    IsUsed = table.Column<bool>(type: "boolean", nullable: false),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_password_reset_tokens", x => x.Id);
                    table.ForeignKey(
                        name: "FK_password_reset_tokens_users_UserId",
                        column: x => x.UserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "user_options",
                columns: table => new
                {
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    OptionId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_user_options", x => new { x.UserId, x.OptionId });
                    table.ForeignKey(
                        name: "FK_user_options_options_OptionId",
                        column: x => x.OptionId,
                        principalTable: "options",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_user_options_users_UserId",
                        column: x => x.UserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "user_relationships",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    SourceUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    TargetUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Type = table.Column<int>(type: "integer", nullable: false),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_user_relationships", x => x.Id);
                    table.ForeignKey(
                        name: "FK_user_relationships_users_SourceUserId",
                        column: x => x.SourceUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_user_relationships_users_TargetUserId",
                        column: x => x.TargetUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "UserReports",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    ReporterUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    ReportedUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Reason = table.Column<int>(type: "integer", nullable: false),
                    Description = table.Column<string>(type: "text", nullable: true),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_UserReports", x => x.Id);
                    table.ForeignKey(
                        name: "FK_UserReports_users_ReportedUserId",
                        column: x => x.ReportedUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_UserReports_users_ReporterUserId",
                        column: x => x.ReporterUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "event_options",
                columns: table => new
                {
                    EventId = table.Column<Guid>(type: "uuid", nullable: false),
                    OptionId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_event_options", x => new { x.EventId, x.OptionId });
                    table.ForeignKey(
                        name: "FK_event_options_events_EventId",
                        column: x => x.EventId,
                        principalTable: "events",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_event_options_options_OptionId",
                        column: x => x.OptionId,
                        principalTable: "options",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "user_events",
                columns: table => new
                {
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    EventId = table.Column<Guid>(type: "uuid", nullable: false),
                    JoinedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false),
                    WasUseful = table.Column<bool>(type: "boolean", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_user_events", x => new { x.UserId, x.EventId });
                    table.ForeignKey(
                        name: "FK_user_events_events_EventId",
                        column: x => x.EventId,
                        principalTable: "events",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_user_events_users_UserId",
                        column: x => x.UserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "chats",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    Type = table.Column<string>(type: "character varying(20)", maxLength: 20, nullable: false),
                    Title = table.Column<string>(type: "character varying(120)", maxLength: 120, nullable: true),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_chats", x => x.Id);
                    table.ForeignKey(
                        name: "FK_chats_meetings_MeetingId",
                        column: x => x.MeetingId,
                        principalTable: "meetings",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "meeting_invitations",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: false),
                    InvitedUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    InvitedByUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Status = table.Column<int>(type: "integer", nullable: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    RespondedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    Message = table.Column<string>(type: "text", nullable: true),
                    MeetingId1 = table.Column<Guid>(type: "uuid", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_meeting_invitations", x => x.Id);
                    table.ForeignKey(
                        name: "FK_meeting_invitations_meetings_MeetingId",
                        column: x => x.MeetingId,
                        principalTable: "meetings",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_meeting_invitations_meetings_MeetingId1",
                        column: x => x.MeetingId1,
                        principalTable: "meetings",
                        principalColumn: "Id");
                    table.ForeignKey(
                        name: "FK_meeting_invitations_users_InvitedByUserId",
                        column: x => x.InvitedByUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_meeting_invitations_users_InvitedUserId",
                        column: x => x.InvitedUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "meeting_participants",
                columns: table => new
                {
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    IsOrganizer = table.Column<bool>(type: "boolean", nullable: false),
                    JoinedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false, defaultValueSql: "now()"),
                    LastReadAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_meeting_participants", x => new { x.MeetingId, x.UserId });
                    table.ForeignKey(
                        name: "FK_meeting_participants_meetings_MeetingId",
                        column: x => x.MeetingId,
                        principalTable: "meetings",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_meeting_participants_users_UserId",
                        column: x => x.UserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "meeting_user_reviews",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: false),
                    ReviewerUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    ReviewedUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Rating = table.Column<int>(type: "integer", nullable: false),
                    Comment = table.Column<string>(type: "character varying(2000)", maxLength: 2000, nullable: true),
                    CreatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: false, defaultValueSql: "NOW()"),
                    UpdatedAt = table.Column<DateTime>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_meeting_user_reviews", x => x.Id);
                    table.ForeignKey(
                        name: "FK_meeting_user_reviews_meetings_MeetingId",
                        column: x => x.MeetingId,
                        principalTable: "meetings",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_meeting_user_reviews_users_ReviewedUserId",
                        column: x => x.ReviewedUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_meeting_user_reviews_users_ReviewerUserId",
                        column: x => x.ReviewerUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "MeetingJoinRequests",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    MeetingId = table.Column<Guid>(type: "uuid", nullable: false),
                    RequesterUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    OrganizerUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Status = table.Column<int>(type: "integer", nullable: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    RespondedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    Message = table.Column<string>(type: "text", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_MeetingJoinRequests", x => x.Id);
                    table.ForeignKey(
                        name: "FK_MeetingJoinRequests_meetings_MeetingId",
                        column: x => x.MeetingId,
                        principalTable: "meetings",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "chat_invites",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    ChatId = table.Column<Guid>(type: "uuid", nullable: false),
                    InvitedUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    InvitedByUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Status = table.Column<string>(type: "character varying(20)", maxLength: 20, nullable: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    RespondedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_chat_invites", x => x.Id);
                    table.ForeignKey(
                        name: "FK_chat_invites_chats_ChatId",
                        column: x => x.ChatId,
                        principalTable: "chats",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "chat_members",
                columns: table => new
                {
                    ChatId = table.Column<Guid>(type: "uuid", nullable: false),
                    UserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Role = table.Column<string>(type: "character varying(20)", maxLength: 20, nullable: false),
                    JoinedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    LeftAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    LastReadAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_chat_members", x => new { x.ChatId, x.UserId });
                    table.ForeignKey(
                        name: "FK_chat_members_chats_ChatId",
                        column: x => x.ChatId,
                        principalTable: "chats",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                });

            migrationBuilder.CreateTable(
                name: "chat_messages",
                columns: table => new
                {
                    Id = table.Column<Guid>(type: "uuid", nullable: false),
                    ChatId = table.Column<Guid>(type: "uuid", nullable: false),
                    SenderUserId = table.Column<Guid>(type: "uuid", nullable: false),
                    Content = table.Column<string>(type: "character varying(4000)", maxLength: 4000, nullable: false),
                    CreatedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: false),
                    EditedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true),
                    DeletedAt = table.Column<DateTimeOffset>(type: "timestamp with time zone", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_chat_messages", x => x.Id);
                    table.ForeignKey(
                        name: "FK_chat_messages_chats_ChatId",
                        column: x => x.ChatId,
                        principalTable: "chats",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_chat_messages_users_SenderUserId",
                        column: x => x.SenderUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.InsertData(
                table: "categories",
                columns: new[] { "Id", "Name" },
                values: new object[,]
                {
                    { 1, "Tipovi aktivnosti" },
                    { 2, "Akademska interesovanja" },
                    { 3, "Stil učenja/druženja" }
                });

            migrationBuilder.InsertData(
                table: "universities",
                columns: new[] { "Id", "Name" },
                values: new object[,]
                {
                    { new Guid("1fb9fc64-7024-4fa7-b107-78ab7049905a"), "Državni univerzitet u Novom Pazaru" },
                    { new Guid("35d854e8-2a71-4db4-9ce4-2ad5c6ab2e16"), "Kriminalističko-policijski univerzitet" },
                    { new Guid("3cad6a5e-8e83-4eb9-9156-e0b2479651d0"), "Univerzitet odbrane" },
                    { new Guid("79b22fc5-3d0c-481c-a176-5dd3c260aec5"), "Univerzitet u Nišu" },
                    { new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7"), "Univerzitet u Beogradu" },
                    { new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "Univerzitet u Kragujevcu" },
                    { new Guid("99f90973-c929-4f35-9d2d-f2cf3913bba4"), "Univerzitet u Novom Sadu" },
                    { new Guid("ea9d1a2c-e179-4efd-af3d-32eb3a833b20"), "Univerzitet u Prištini" }
                });

            migrationBuilder.InsertData(
                table: "faculties",
                columns: new[] { "Id", "EmailDomain", "Name", "UniversityId" },
                values: new object[,]
                {
                    { new Guid("11111111-1111-1111-1111-111111111111"), "pmf.kg.ac.rs", "Prirodno-matematički fakultet Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("22222222-2222-2222-2222-222222222222"), "jura.kg.ac.rs", "Pravni fakultet Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("33333333-3333-3333-3333-333333333333"), "ekfak.kg.ac.rs", "Ekonomski fakultet Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("44444444-4444-4444-4444-444444444444"), "mfkg.kg.ac.rs", "Mašinski fakultet Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("55555555-5555-5555-5555-555555555555"), "ftn.kg.ac.rs", "Fakultet tehničkih nauka Čačak", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("66666666-6666-6666-6666-666666666666"), "pefja.kg.ac.rs", "Pedagoški fakultet u Jagodini", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("77777777-7777-7777-7777-777777777777"), "filum.kg.ac.rs", "Filološko-umetnički fakultet Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("88888888-8888-8888-8888-888888888888"), "medf.kg.ac.rs", "Fakultet medicinskih nauka Kragujevac", new Guid("97795f66-dc41-4622-8c01-050cf3590fa9") },
                    { new Guid("a2a2a2a2-2222-2222-2222-a2a2a2a2a2a2"), "ff.bg.ac.rs", "Fizički fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a3a3a3a3-3333-3333-3333-a3a3a3a3a3a3"), "matf.bg.ac.rs", "Matematički fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a4a4a4a4-4444-4444-4444-a4a4a4a4a4a4"), "ftn.bg.ac.rs", "Fakultet tehničkih nauka Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a5a5a5a5-5555-5555-5555-a5a5a5a5a5a5"), "ius.bg.ac.rs", "Pravni fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a6a6a6a6-6666-6666-6666-a6a6a6a6a6a6"), "ekof.bg.ac.rs", "Ekonomski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a7a7a7a7-7777-7777-7777-a7a7a7a7a7a7"), "med.bg.ac.rs", "Medicinski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a8a8a8a8-8888-8888-8888-a8a8a8a8a8a8"), "stomf.bg.ac.rs", "Stomatološki fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("a9a9a9a9-9999-9999-9999-a9a9a9a9a9a9"), "pharmacy.bg.ac.rs", "Farmaceutski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), "etf.bg.ac.rs", "Elektrotehnički fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b1b1b1b1-1111-2222-3333-b1b1b1b1b1b1"), "sf.bg.ac.rs", "Saobraćajni fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b2b2b2b2-2222-3333-4444-b2b2b2b2b2b2"), "mas.bg.ac.rs", "Mašinski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b3b3b3b3-3333-4444-5555-b3b3b3b3b3b3"), "arh.bg.ac.rs", "Arhitektonski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b4b4b4b4-4444-5555-6666-b4b4b4b4b4b4"), "grf.bg.ac.rs", "Građevinski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b5b5b5b5-5555-6666-7777-b5b5b5b5b5b5"), "fpu.bg.ac.rs", "Fakultet primenjenih umetnosti Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("b6b6b6b6-6666-7777-8888-b6b6b6b6b6b6"), "f.bg.ac.rs", "Filozofski fakultet Beograd", new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7") },
                    { new Guid("bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "pmf.uns.ac.rs", "Prirodno-matematički fakultet Novi Sad", new Guid("99f90973-c929-4f35-9d2d-f2cf3913bba4") },
                    { new Guid("ccccccc3-cccc-cccc-cccc-cccccccccccc"), "elfak.ni.ac.rs", "Elektronski fakultet Niš", new Guid("79b22fc5-3d0c-481c-a176-5dd3c260aec5") },
                    { new Guid("ddddddd4-dddd-dddd-dddd-dddddddddddd"), "kpu.edu.rs", "Kriminalističko-policijski univerzitet", new Guid("35d854e8-2a71-4db4-9ce4-2ad5c6ab2e16") },
                    { new Guid("eeeeeee5-eeee-eeee-eeee-eeeeeeeeeeee"), "va.mod.gov.rs", "Vojna akademija", new Guid("3cad6a5e-8e83-4eb9-9156-e0b2479651d0") },
                    { new Guid("fffffff6-ffff-ffff-ffff-ffffffffffff"), "np.ac.rs", "Državni univerzitet u Novom Pazaru", new Guid("1fb9fc64-7024-4fa7-b107-78ab7049905a") }
                });

            migrationBuilder.InsertData(
                table: "options",
                columns: new[] { "Id", "CategoryId", "ImageUrl", "Name" },
                values: new object[,]
                {
                    { 1, 1, "uploads/aktivnosti/ucenje.svg", "Učenje" },
                    { 2, 1, "uploads/aktivnosti/projekti.svg", "Projekti" },
                    { 3, 1, "uploads/aktivnosti/kafa.svg", "Kafa" },
                    { 4, 1, "uploads/aktivnosti/bioskop.svg", "Bioskop" },
                    { 5, 1, "uploads/aktivnosti/sport.svg", "Sport" },
                    { 6, 1, "uploads/aktivnosti/muzika.svg", "Muzika" },
                    { 7, 1, "uploads/aktivnosti/shopping.svg", "Shopping" },
                    { 8, 1, "uploads/aktivnosti/restoran.svg", "Restoran" },
                    { 9, 1, "uploads/aktivnosti/igrice.svg", "Igrice" },
                    { 10, 2, "uploads/aktivnosti/matematika.svg", "Matematika" },
                    { 11, 2, "uploads/aktivnosti/informatika.svg", "Informatika" },
                    { 12, 2, "uploads/aktivnosti/programiranje.svg", "Programiranje" },
                    { 13, 2, "uploads/aktivnosti/ekonomija.svg", "Ekonomija" },
                    { 14, 2, "uploads/aktivnosti/medicina.svg", "Medicina" },
                    { 15, 2, "uploads/aktivnosti/hemija.svg", "Hemija" },
                    { 16, 2, "uploads/aktivnosti/pravo.svg", "Pravo" },
                    { 17, 2, "uploads/aktivnosti/umetnost.svg", "Umetnost" },
                    { 18, 2, "uploads/aktivnosti/geografija.svg", "Geografija" },
                    { 19, 2, "uploads/aktivnosti/fizika.svg", "Fizika" },
                    { 20, 2, "uploads/aktivnosti/jezici.svg", "Jezici" },
                    { 21, 3, "uploads/aktivnosti/mala_grupa.svg", "Mala grupa" },
                    { 22, 3, "uploads/aktivnosti/veca_grupa.svg", "Veća grupa" },
                    { 23, 3, "uploads/aktivnosti/online.svg", "Online" },
                    { 24, 3, "uploads/aktivnosti/uzivo.svg", "Uživo" },
                    { 25, 3, "uploads/aktivnosti/1_na_1.svg", "1 na 1" },
                    { 26, 3, "uploads/aktivnosti/tim.svg", "Tim" },
                    { 27, 3, "uploads/aktivnosti/hibridno.svg", "Hibridno" },
                    { 28, 3, "uploads/aktivnosti/radionica.svg", "Radionica" }
                });

            migrationBuilder.InsertData(
                table: "study_programs",
                columns: new[] { "Id", "FacultyId", "Name" },
                values: new object[,]
                {
                    { new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika" },
                    { new Guid("88888888-1111-2222-3333-444444444444"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika (MAS)" },
                    { new Guid("99999999-1111-2222-3333-555555555555"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika (DAS)" }
                });

            migrationBuilder.InsertData(
                table: "users",
                columns: new[] { "Id", "City", "CreatedAt", "Email", "EmailConfirmed", "FacultyId", "FirstName", "Gender", "LastName", "Latitude", "LocationAccuracyMeters", "LocationSource", "LocationUpdatedAt", "Longitude", "PasswordHash", "ProfileImageUrl", "Status", "StatusUpdatedAt", "StudyProgramId", "StudyYearId", "UniversityId", "Username" },
                values: new object[,]
                {
                    { new Guid("010c759a-de85-4902-981b-08612804e01c"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7330), "jelena.markovic@jura.kg.ac.rs", true, new Guid("22222222-2222-2222-2222-222222222222"), "Jelena", "Female", "Marković", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7330), null, null, new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "jelenam" },
                    { new Guid("34e2492b-1008-4192-acd3-dcd371a6e292"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7327), "marko.jovanovic@mfkg.kg.ac.rs", true, new Guid("44444444-4444-4444-4444-444444444444"), "Marko", "Male", "Jovanović", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7327), null, null, new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "markoj" },
                    { new Guid("4a649fb1-a4e8-440a-a5a4-9e87392778fc"), "Beograd", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7306), "nikola.stojanovic@matf.bg.ac.rs", true, new Guid("a3a3a3a3-3333-3333-3333-a3a3a3a3a3a3"), "Nikola", "Male", "Stojanović", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7307), null, null, new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7"), "nikolas" },
                    { new Guid("81916c08-a954-4742-9b7b-71022716fcde"), "Čačak", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7324), "alex.kovacevic@ftn.kg.ac.rs", true, new Guid("55555555-5555-5555-5555-555555555555"), "Alex", "Male", "Kovačević", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7324), null, null, new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "alexk" },
                    { new Guid("94a307ed-2779-473b-981e-a69f612200cc"), "Novi Sad", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7313), "ana.petrovic@pmf.uns.ac.rs", true, new Guid("bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "Ana", "Female", "Petrović", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7314), null, null, new Guid("99f90973-c929-4f35-9d2d-f2cf3913bba4"), "anap" },
                    { new Guid("a32dcf6b-617c-45c5-b566-48c0c2b805cd"), "Novi Sad", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7317), "ivana.lukic@pmf.uns.ac.rs", true, new Guid("bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "Ivana", "Female", "Lukić", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7317), null, null, new Guid("99f90973-c929-4f35-9d2d-f2cf3913bba4"), "ivanalu" },
                    { new Guid("cccccccc-cccc-cccc-cccc-cccccccccccc"), "Niš", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7321), "ceca.cvetkovic@elfak.ni.ac.rs", true, new Guid("ccccccc3-cccc-cccc-cccc-cccccccccccc"), "Ceca", "Female", "Cvetković", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7321), null, null, new Guid("79b22fc5-3d0c-481c-a176-5dd3c260aec5"), "ceca19" },
                    { new Guid("dddddddd-dddd-dddd-dddd-dddddddddddd"), "Beograd", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7299), "dusan.dj@etf.bg.ac.rs", true, new Guid("aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), "Dusan", "Male", "Djordjević", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7300), null, null, new Guid("867c90c5-9187-44ce-809a-c50ce854b3b7"), "dusan22" },
                    { new Guid("ffa2c273-9452-473c-9f42-18ae796d1ff8"), "Beograd", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7309), "stefan.radovic@kpu.edu.rs", true, new Guid("ddddddd4-dddd-dddd-dddd-dddddddddddd"), "Stefan", "Male", "Radović", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7310), null, null, new Guid("35d854e8-2a71-4db4-9ce4-2ad5c6ab2e16"), "stefanr" }
                });

            migrationBuilder.InsertData(
                table: "events",
                columns: new[] { "Id", "CreatedAt", "CreatedByUserId", "Description", "EndTime", "ImageUrl", "IsCanceled", "Location", "StartTime", "Title" },
                values: new object[] { new Guid("aaaaaaaa-0000-0000-0000-000000000005"), new DateTime(2026, 1, 20, 12, 0, 0, 0, DateTimeKind.Utc), new Guid("ffa2c273-9452-473c-9f42-18ae796d1ff8"), "Druženje i diskusija o Unity game dev-u", new DateTime(2026, 2, 15, 21, 0, 0, 0, DateTimeKind.Utc), null, false, "IT Hub Kragujevac", new DateTime(2026, 2, 15, 19, 0, 0, 0, DateTimeKind.Utc), "Game Dev Meetup" });

            migrationBuilder.InsertData(
                table: "meetings",
                columns: new[] { "Id", "ActivityTypeOptionId", "Description", "ImageUrl", "IsOnline", "IsPublic", "Location", "MaxParticipants", "OnlineMeetingUrl", "OrganizerId", "StartsAt", "Title" },
                values: new object[,]
                {
                    { new Guid("11111111-0000-0000-0000-000000000005"), 3, "DS & Algo", null, false, true, "ETF Belgrade - Room 12", 40, null, new Guid("81916c08-a954-4742-9b7b-71022716fcde"), new DateTimeOffset(new DateTime(2026, 1, 19, 19, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Algorithms Workshop" },
                    { new Guid("11111111-0000-0000-0000-000000000006"), 15, "SQL & DB modeling", null, false, true, "FTN Novi Sad - Room 3", 35, null, new Guid("ffa2c273-9452-473c-9f42-18ae796d1ff8"), new DateTimeOffset(new DateTime(2026, 1, 20, 20, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Database Study Night" },
                    { new Guid("11111111-0000-0000-0000-000000000008"), 1, "Mathematical analysis", null, false, true, "PMF Novi Sad - Room 210", 20, null, new Guid("94a307ed-2779-473b-981e-a69f612200cc"), new DateTimeOffset(new DateTime(2026, 1, 22, 17, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Study Group: Analysis" },
                    { new Guid("11111111-0000-0000-0000-000000000009"), 9, "Colloquium preparation", null, false, true, "Library", 15, null, new Guid("010c759a-de85-4902-981b-08612804e01c"), new DateTimeOffset(new DateTime(2026, 1, 23, 16, 30, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Colloquium Prep" }
                });

            migrationBuilder.InsertData(
                table: "study_years",
                columns: new[] { "Id", "Code", "Level", "StudyProgramId", "YearNumber" },
                values: new object[,]
                {
                    { new Guid("11111111-1111-1111-1111-111111111111"), "OAS-1", "OAS", new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), 1 },
                    { new Guid("11111111-1111-1111-1111-111111111112"), "OAS-2", "OAS", new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), 2 },
                    { new Guid("11111111-1111-1111-1111-111111111113"), "OAS-3", "OAS", new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), 3 },
                    { new Guid("11111111-1111-1111-1111-111111111114"), "OAS-4", "OAS", new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), 4 },
                    { new Guid("22222222-2222-2222-2222-222222222221"), "MAS-1", "MAS", new Guid("88888888-1111-2222-3333-444444444444"), 1 },
                    { new Guid("22222222-2222-2222-2222-222222222222"), "MAS-2", "MAS", new Guid("88888888-1111-2222-3333-444444444444"), 2 },
                    { new Guid("33333333-3333-3333-3333-333333333331"), "DAS-1", "DAS", new Guid("99999999-1111-2222-3333-555555555555"), 1 },
                    { new Guid("33333333-3333-3333-3333-333333333332"), "DAS-2", "DAS", new Guid("99999999-1111-2222-3333-555555555555"), 2 },
                    { new Guid("33333333-3333-3333-3333-333333333333"), "DAS-3", "DAS", new Guid("99999999-1111-2222-3333-555555555555"), 3 }
                });

            migrationBuilder.InsertData(
                table: "users",
                columns: new[] { "Id", "City", "CreatedAt", "Email", "EmailConfirmed", "FacultyId", "FirstName", "Gender", "LastName", "LastSeenAt", "Latitude", "LocationAccuracyMeters", "LocationSource", "LocationUpdatedAt", "Longitude", "PasswordHash", "PresenceUpdatedAt", "ProfileImageUrl", "Status", "StatusUpdatedAt", "StudyProgramId", "StudyYearId", "UniversityId", "Username" },
                values: new object[,]
                {
<<<<<<<< HEAD:server/ByStudents4Students/MulletProof.ByStudents4Students.Infrastructure/Migrations/20260127142356_InitialCreate.cs
                    { new Guid("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7289), "31-2022@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", "Female", "Vukajlovic", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7289), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "ana" },
                    { new Guid("34e2492b-1008-4192-acd3-dcd371a6e295"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7296), "49-2022@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Emilija", "Female", "Djordjevic", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7296), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "emily" },
                    { new Guid("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7282), "ana.ilic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", "Female", "Ilić", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7283), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "anai" },
                    { new Guid("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7264), "24-2021@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", "Female", "Anić", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7265), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "ana21" },
                    { new Guid("ae7eb9dc-a173-4389-8370-0c90c9c06053"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7286), "70-2022@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Tomislav", "Male", "Manojlovic", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7286), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "toma" },
                    { new Guid("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7270), "23-2020@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Boris", "Male", "Borić", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7270), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "boris20" },
                    { new Guid("cf7475d9-6dd2-4903-837a-5238233b933d"), "Kragujevac", new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7273), "marko.petrovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Marko", "Male", "Petrović", null, null, null, null, null, "ovde-stavi-svoj-hash", null, 1, new DateTime(2026, 1, 27, 14, 23, 56, 481, DateTimeKind.Utc).AddTicks(7274), new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), new Guid("97795f66-dc41-4622-8c01-050cf3590fa9"), "markop" }
========
                    { new Guid("010c759a-de85-4902-981b-08612804e01c"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3905), "jelena.markovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Jelena", null, "Marković", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111113"), null, "jelenam" },
                    { new Guid("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3836), "milica.stojanovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Milica", null, "Stojanović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), null, "milicas" },
                    { new Guid("34e2492b-1008-4192-acd3-dcd371a6e292"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3885), "marko.jovanovic@kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Marko", null, "Jovanović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "markoj" },
                    { new Guid("34e2492b-1008-4192-acd3-dcd371a6e295"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3770), "49-2022@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Emilija", null, "Djordjevic", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), null, "emily" },
                    { new Guid("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3789), "ana.ilic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", null, "Ilić", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), null, "anai" },
                    { new Guid("4a649fb1-a4e8-440a-a5a4-9e87392778fc"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3916), "nikola.stojanovic@etf.bg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Nikola", null, "Stojanović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111114"), null, "nikolas" },
                    { new Guid("81916c08-a954-4742-9b7b-71022716fcde"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3863), "alex.kovacevic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Alex", null, "Kovačević", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "alexk" },
                    { new Guid("94a307ed-2779-473b-981e-a69f612200cc"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3895), "ana.petrovic@pmf.uns.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", null, "Petrović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), null, "anap" },
                    { new Guid("a32dcf6b-617c-45c5-b566-48c0c2b805cd"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3934), "ivana.lukic@ftn.bg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ivana", null, "Lukić", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "ivanalu" },
                    { new Guid("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3716), "24-2021@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ana", null, "Anić", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "ana21" },
                    { new Guid("ae7eb9dc-a173-4389-8370-0c90c9c06053"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3825), "nikola.jovanovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Nikola", null, "Jovanović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111113"), null, "nikolaj" },
                    { new Guid("bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3734), "23-2020@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Boris", null, "Borić", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), null, "boris20" },
                    { new Guid("cccccccc-cccc-cccc-cccc-cccccccccccc"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3747), "20-2019@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Ceca", null, "Cvetković", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111113"), null, "ceca19" },
                    { new Guid("cf7475d9-6dd2-4903-837a-5238233b933d"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3779), "marko.petrovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Marko", null, "Petrović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "markop" },
                    { new Guid("dddddddd-dddd-dddd-dddd-dddddddddddd"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3758), "12-2022@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Dusan", null, "Djordjević", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), null, "dusan22" },
                    { new Guid("ffa2c273-9452-473c-9f42-18ae796d1ff8"), null, new DateTime(2026, 1, 28, 1, 36, 35, 2, DateTimeKind.Utc).AddTicks(3875), "stefan.radovic@pmf.kg.ac.rs", true, new Guid("11111111-1111-1111-1111-111111111111"), "Stefan", null, "Radović", null, null, null, null, null, null, "", null, null, 1, null, new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111112"), null, "stefanr" }
>>>>>>>> origin/emili-backend-local:server/ByStudents4Students/MulletProof.ByStudents4Students.Infrastructure/Migrations/20260128013636_InitialCreate.cs
                });

            migrationBuilder.InsertData(
                table: "events",
                columns: new[] { "Id", "CreatedAt", "CreatedByUserId", "Description", "EndTime", "ImageUrl", "IsCanceled", "Location", "StartTime", "Title" },
                values: new object[,]
                {
                    { new Guid("aaaaaaaa-0000-0000-0000-000000000001"), new DateTime(2026, 1, 20, 12, 0, 0, 0, DateTimeKind.Utc), new Guid("cf7475d9-6dd2-4903-837a-5238233b933d"), "Zajedničko učenje za ispit iz OOP-a", new DateTime(2026, 2, 1, 20, 0, 0, 0, DateTimeKind.Utc), null, false, "PMF Kragujevac - učionica 101", new DateTime(2026, 2, 1, 18, 0, 0, 0, DateTimeKind.Utc), "Java Study Group" },
                    { new Guid("aaaaaaaa-0000-0000-0000-000000000002"), new DateTime(2026, 1, 20, 12, 0, 0, 0, DateTimeKind.Utc), new Guid("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"), "Pripreme za kolokvijum iz matematike", new DateTime(2026, 2, 3, 19, 0, 0, 0, DateTimeKind.Utc), "/uploads/28518acd-7791-4804-afc3-60f0e1e1d96d.jpeg", false, "PMF Kragujevac - amfiteatar A", new DateTime(2026, 2, 3, 17, 0, 0, 0, DateTimeKind.Utc), "Matematika 1 – pripreme" },
                    { new Guid("aaaaaaaa-0000-0000-0000-000000000003"), new DateTime(2026, 1, 20, 12, 0, 0, 0, DateTimeKind.Utc), new Guid("ae7eb9dc-a173-4389-8370-0c90c9c06053"), "24h studentski hackathon", new DateTime(2026, 2, 11, 10, 0, 0, 0, DateTimeKind.Utc), "https://example.com/hackathon.png", false, "Studentski centar Kragujevac", new DateTime(2026, 2, 10, 10, 0, 0, 0, DateTimeKind.Utc), "Hackathon Weekend" },
                    { new Guid("aaaaaaaa-0000-0000-0000-000000000004"), new DateTime(2026, 1, 20, 12, 0, 0, 0, DateTimeKind.Utc), new Guid("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"), "Radionica o PostgreSQL i SQL osnovama", new DateTime(2026, 2, 5, 18, 0, 0, 0, DateTimeKind.Utc), null, false, "Online (Zoom)", new DateTime(2026, 2, 5, 16, 0, 0, 0, DateTimeKind.Utc), "SQL Workshop" }
                });

            migrationBuilder.InsertData(
                table: "meetings",
                columns: new[] { "Id", "ActivityTypeOptionId", "Description", "ImageUrl", "IsOnline", "IsPublic", "Location", "MaxParticipants", "OnlineMeetingUrl", "OrganizerId", "StartsAt", "Title" },
                values: new object[,]
                {
                    { new Guid("11111111-0000-0000-0000-000000000001"), 5, "Algebra exercises", null, false, true, "PMF Kragujevac - Room 101", 20, null, new Guid("cf7475d9-6dd2-4903-837a-5238233b933d"), new DateTimeOffset(new DateTime(2026, 1, 15, 18, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Math Study Group" },
                    { new Guid("11111111-0000-0000-0000-000000000002"), 12, "C# algorithms", null, false, true, "PMF Kragujevac - Lab 2", 25, null, new Guid("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"), new DateTimeOffset(new DateTime(2026, 1, 16, 17, 30, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Programming Practice" },
                    { new Guid("11111111-0000-0000-0000-000000000003"), 7, "Physics problems", null, false, true, "Online - Discord", 30, null, new Guid("ae7eb9dc-a173-4389-8370-0c90c9c06053"), new DateTimeOffset(new DateTime(2026, 1, 17, 16, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Physics Homework Meetup" },
                    { new Guid("11111111-0000-0000-0000-000000000004"), 20, "Exam prep", null, false, true, "Library Kragujevac", 50, null, new Guid("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"), new DateTimeOffset(new DateTime(2026, 1, 18, 12, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Exam Preparation Session" },
                    { new Guid("11111111-0000-0000-0000-000000000007"), 28, "Semester project planning", null, false, true, "Online - Teams", 10, null, new Guid("34e2492b-1008-4192-acd3-dcd371a6e295"), new DateTimeOffset(new DateTime(2026, 1, 21, 18, 0, 0, 0, DateTimeKind.Unspecified), new TimeSpan(0, 1, 0, 0, 0)), "Project Planning Meeting" }
                });

            migrationBuilder.CreateIndex(
                name: "IX_chat_invites_ChatId",
                table: "chat_invites",
                column: "ChatId");

            migrationBuilder.CreateIndex(
                name: "IX_chat_invites_ChatId_InvitedUserId_Status",
                table: "chat_invites",
                columns: new[] { "ChatId", "InvitedUserId", "Status" },
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_chat_invites_CreatedAt",
                table: "chat_invites",
                column: "CreatedAt");

            migrationBuilder.CreateIndex(
                name: "IX_chat_invites_InvitedUserId_Status",
                table: "chat_invites",
                columns: new[] { "InvitedUserId", "Status" });

            migrationBuilder.CreateIndex(
                name: "IX_chat_members_ChatId_LeftAt",
                table: "chat_members",
                columns: new[] { "ChatId", "LeftAt" });

            migrationBuilder.CreateIndex(
                name: "IX_chat_members_UserId",
                table: "chat_members",
                column: "UserId");

            migrationBuilder.CreateIndex(
                name: "IX_chat_members_UserId_LeftAt",
                table: "chat_members",
                columns: new[] { "UserId", "LeftAt" });

            migrationBuilder.CreateIndex(
                name: "IX_chat_messages_ChatId_CreatedAt",
                table: "chat_messages",
                columns: new[] { "ChatId", "CreatedAt" });

            migrationBuilder.CreateIndex(
                name: "IX_chat_messages_DeletedAt",
                table: "chat_messages",
                column: "DeletedAt");

            migrationBuilder.CreateIndex(
                name: "IX_chat_messages_SenderUserId",
                table: "chat_messages",
                column: "SenderUserId");

            migrationBuilder.CreateIndex(
                name: "IX_chats_CreatedAt",
                table: "chats",
                column: "CreatedAt");

            migrationBuilder.CreateIndex(
                name: "IX_chats_MeetingId",
                table: "chats",
                column: "MeetingId",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_chats_Type",
                table: "chats",
                column: "Type");

            migrationBuilder.CreateIndex(
                name: "IX_EmailVerificationTokens_UserId",
                table: "EmailVerificationTokens",
                column: "UserId");

            migrationBuilder.CreateIndex(
                name: "IX_event_options_OptionId",
                table: "event_options",
                column: "OptionId");

            migrationBuilder.CreateIndex(
                name: "IX_events_CreatedByUserId",
                table: "events",
                column: "CreatedByUserId");

            migrationBuilder.CreateIndex(
                name: "IX_faculties_Name",
                table: "faculties",
                column: "Name",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_faculties_UniversityId",
                table: "faculties",
                column: "UniversityId");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_invitations_InvitedByUserId",
                table: "meeting_invitations",
                column: "InvitedByUserId");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_invitations_InvitedUserId",
                table: "meeting_invitations",
                column: "InvitedUserId");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_invitations_MeetingId_InvitedUserId",
                table: "meeting_invitations",
                columns: new[] { "MeetingId", "InvitedUserId" },
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_meeting_invitations_MeetingId1",
                table: "meeting_invitations",
                column: "MeetingId1");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_participants_UserId",
                table: "meeting_participants",
                column: "UserId");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_user_reviews_MeetingId_ReviewerUserId_ReviewedUserId",
                table: "meeting_user_reviews",
                columns: new[] { "MeetingId", "ReviewerUserId", "ReviewedUserId" },
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_meeting_user_reviews_ReviewedUserId",
                table: "meeting_user_reviews",
                column: "ReviewedUserId");

            migrationBuilder.CreateIndex(
                name: "IX_meeting_user_reviews_ReviewerUserId",
                table: "meeting_user_reviews",
                column: "ReviewerUserId");

            migrationBuilder.CreateIndex(
                name: "IX_MeetingJoinRequests_MeetingId",
                table: "MeetingJoinRequests",
                column: "MeetingId");

            migrationBuilder.CreateIndex(
                name: "IX_meetings_ActivityTypeOptionId",
                table: "meetings",
                column: "ActivityTypeOptionId");

            migrationBuilder.CreateIndex(
                name: "IX_meetings_OrganizerId",
                table: "meetings",
                column: "OrganizerId");

            migrationBuilder.CreateIndex(
                name: "IX_meetings_StartsAt",
                table: "meetings",
                column: "StartsAt");

            migrationBuilder.CreateIndex(
                name: "IX_notifications_UserId",
                table: "notifications",
                column: "UserId");

            migrationBuilder.CreateIndex(
                name: "IX_notifications_UserId_IsRead_CreatedAt",
                table: "notifications",
                columns: new[] { "UserId", "IsRead", "CreatedAt" });

            migrationBuilder.CreateIndex(
                name: "IX_options_CategoryId",
                table: "options",
                column: "CategoryId");

            migrationBuilder.CreateIndex(
                name: "IX_password_reset_tokens_TokenHash",
                table: "password_reset_tokens",
                column: "TokenHash",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_password_reset_tokens_UserId",
                table: "password_reset_tokens",
                column: "UserId");

            migrationBuilder.CreateIndex(
                name: "IX_study_programs_FacultyId",
                table: "study_programs",
                column: "FacultyId");

            migrationBuilder.CreateIndex(
                name: "IX_study_programs_Name",
                table: "study_programs",
                column: "Name",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_study_years_StudyProgramId",
                table: "study_years",
                column: "StudyProgramId");

            migrationBuilder.CreateIndex(
                name: "IX_universities_Name",
                table: "universities",
                column: "Name",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_user_events_EventId",
                table: "user_events",
                column: "EventId");

            migrationBuilder.CreateIndex(
                name: "IX_user_options_OptionId",
                table: "user_options",
                column: "OptionId");

            migrationBuilder.CreateIndex(
                name: "IX_user_relationships_SourceUserId",
                table: "user_relationships",
                column: "SourceUserId");

            migrationBuilder.CreateIndex(
                name: "IX_user_relationships_TargetUserId",
                table: "user_relationships",
                column: "TargetUserId");

            migrationBuilder.CreateIndex(
                name: "IX_UserReports_ReportedUserId",
                table: "UserReports",
                column: "ReportedUserId");

            migrationBuilder.CreateIndex(
                name: "IX_UserReports_ReporterUserId",
                table: "UserReports",
                column: "ReporterUserId");

            migrationBuilder.CreateIndex(
                name: "IX_users_Email",
                table: "users",
                column: "Email",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_users_FacultyId",
                table: "users",
                column: "FacultyId");

            migrationBuilder.CreateIndex(
                name: "IX_users_StudyProgramId",
                table: "users",
                column: "StudyProgramId");

            migrationBuilder.CreateIndex(
                name: "IX_users_StudyYearId",
                table: "users",
                column: "StudyYearId");

            migrationBuilder.CreateIndex(
                name: "IX_users_UniversityId",
                table: "users",
                column: "UniversityId");

            migrationBuilder.CreateIndex(
                name: "IX_users_Username",
                table: "users",
                column: "Username",
                unique: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "chat_invites");

            migrationBuilder.DropTable(
                name: "chat_members");

            migrationBuilder.DropTable(
                name: "chat_messages");

            migrationBuilder.DropTable(
                name: "EmailVerificationTokens");

            migrationBuilder.DropTable(
                name: "event_options");

            migrationBuilder.DropTable(
                name: "FcmTokens");

            migrationBuilder.DropTable(
                name: "meeting_invitations");

            migrationBuilder.DropTable(
                name: "meeting_participants");

            migrationBuilder.DropTable(
                name: "meeting_user_reviews");

            migrationBuilder.DropTable(
                name: "MeetingJoinRequests");

            migrationBuilder.DropTable(
                name: "notifications");

            migrationBuilder.DropTable(
                name: "password_reset_tokens");

            migrationBuilder.DropTable(
                name: "user_events");

            migrationBuilder.DropTable(
                name: "user_options");

            migrationBuilder.DropTable(
                name: "user_relationships");

            migrationBuilder.DropTable(
                name: "UserReports");

            migrationBuilder.DropTable(
                name: "chats");

            migrationBuilder.DropTable(
                name: "events");

            migrationBuilder.DropTable(
                name: "meetings");

            migrationBuilder.DropTable(
                name: "options");

            migrationBuilder.DropTable(
                name: "users");

            migrationBuilder.DropTable(
                name: "categories");

            migrationBuilder.DropTable(
                name: "study_years");

            migrationBuilder.DropTable(
                name: "study_programs");

            migrationBuilder.DropTable(
                name: "faculties");

            migrationBuilder.DropTable(
                name: "universities");
        }
    }
}
