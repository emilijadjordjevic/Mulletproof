using System;
using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace MulletProof.ByStudents4Students.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class Week4 : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_EmailVerificationTokens_Users_UserId",
                table: "EmailVerificationTokens");

            migrationBuilder.DropForeignKey(
                name: "FK_user_options_Users_UserId",
                table: "user_options");

            migrationBuilder.DropForeignKey(
                name: "FK_Users_faculties_FacultyId",
                table: "Users");

            migrationBuilder.DropForeignKey(
                name: "FK_Users_study_programs_StudyProgramId",
                table: "Users");

            migrationBuilder.DropForeignKey(
                name: "FK_Users_study_years_StudyYearId",
                table: "Users");

            migrationBuilder.DropForeignKey(
                name: "FK_Users_universities_UniversityId",
                table: "Users");

            migrationBuilder.DropPrimaryKey(
                name: "PK_Users",
                table: "Users");

            migrationBuilder.RenameTable(
                name: "Users",
                newName: "users");

            migrationBuilder.RenameIndex(
                name: "IX_Users_Username",
                table: "users",
                newName: "IX_users_Username");

            migrationBuilder.RenameIndex(
                name: "IX_Users_UniversityId",
                table: "users",
                newName: "IX_users_UniversityId");

            migrationBuilder.RenameIndex(
                name: "IX_Users_StudyYearId",
                table: "users",
                newName: "IX_users_StudyYearId");

            migrationBuilder.RenameIndex(
                name: "IX_Users_StudyProgramId",
                table: "users",
                newName: "IX_users_StudyProgramId");

            migrationBuilder.RenameIndex(
                name: "IX_Users_FacultyId",
                table: "users",
                newName: "IX_users_FacultyId");

            migrationBuilder.RenameIndex(
                name: "IX_Users_Email",
                table: "users",
                newName: "IX_users_Email");

            migrationBuilder.AddPrimaryKey(
                name: "PK_users",
                table: "users",
                column: "Id");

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
                        onDelete: ReferentialAction.Restrict);
                    table.ForeignKey(
                        name: "FK_user_relationships_users_TargetUserId",
                        column: x => x.TargetUserId,
                        principalTable: "users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Restrict);
                });

            migrationBuilder.CreateIndex(
                name: "IX_user_relationships_SourceUserId",
                table: "user_relationships",
                column: "SourceUserId");

            migrationBuilder.CreateIndex(
                name: "IX_user_relationships_TargetUserId",
                table: "user_relationships",
                column: "TargetUserId");

            migrationBuilder.AddForeignKey(
                name: "FK_EmailVerificationTokens_users_UserId",
                table: "EmailVerificationTokens",
                column: "UserId",
                principalTable: "users",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_user_options_users_UserId",
                table: "user_options",
                column: "UserId",
                principalTable: "users",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_users_faculties_FacultyId",
                table: "users",
                column: "FacultyId",
                principalTable: "faculties",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_users_study_programs_StudyProgramId",
                table: "users",
                column: "StudyProgramId",
                principalTable: "study_programs",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_users_study_years_StudyYearId",
                table: "users",
                column: "StudyYearId",
                principalTable: "study_years",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_users_universities_UniversityId",
                table: "users",
                column: "UniversityId",
                principalTable: "universities",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_EmailVerificationTokens_users_UserId",
                table: "EmailVerificationTokens");

            migrationBuilder.DropForeignKey(
                name: "FK_user_options_users_UserId",
                table: "user_options");

            migrationBuilder.DropForeignKey(
                name: "FK_users_faculties_FacultyId",
                table: "users");

            migrationBuilder.DropForeignKey(
                name: "FK_users_study_programs_StudyProgramId",
                table: "users");

            migrationBuilder.DropForeignKey(
                name: "FK_users_study_years_StudyYearId",
                table: "users");

            migrationBuilder.DropForeignKey(
                name: "FK_users_universities_UniversityId",
                table: "users");

            migrationBuilder.DropTable(
                name: "user_relationships");

            migrationBuilder.DropPrimaryKey(
                name: "PK_users",
                table: "users");

            migrationBuilder.RenameTable(
                name: "users",
                newName: "Users");

            migrationBuilder.RenameIndex(
                name: "IX_users_Username",
                table: "Users",
                newName: "IX_Users_Username");

            migrationBuilder.RenameIndex(
                name: "IX_users_UniversityId",
                table: "Users",
                newName: "IX_Users_UniversityId");

            migrationBuilder.RenameIndex(
                name: "IX_users_StudyYearId",
                table: "Users",
                newName: "IX_Users_StudyYearId");

            migrationBuilder.RenameIndex(
                name: "IX_users_StudyProgramId",
                table: "Users",
                newName: "IX_Users_StudyProgramId");

            migrationBuilder.RenameIndex(
                name: "IX_users_FacultyId",
                table: "Users",
                newName: "IX_Users_FacultyId");

            migrationBuilder.RenameIndex(
                name: "IX_users_Email",
                table: "Users",
                newName: "IX_Users_Email");

            migrationBuilder.AddPrimaryKey(
                name: "PK_Users",
                table: "Users",
                column: "Id");

            migrationBuilder.AddForeignKey(
                name: "FK_EmailVerificationTokens_Users_UserId",
                table: "EmailVerificationTokens",
                column: "UserId",
                principalTable: "Users",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_user_options_Users_UserId",
                table: "user_options",
                column: "UserId",
                principalTable: "Users",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_Users_faculties_FacultyId",
                table: "Users",
                column: "FacultyId",
                principalTable: "faculties",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_Users_study_programs_StudyProgramId",
                table: "Users",
                column: "StudyProgramId",
                principalTable: "study_programs",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_Users_study_years_StudyYearId",
                table: "Users",
                column: "StudyYearId",
                principalTable: "study_years",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);

            migrationBuilder.AddForeignKey(
                name: "FK_Users_universities_UniversityId",
                table: "Users",
                column: "UniversityId",
                principalTable: "universities",
                principalColumn: "Id",
                onDelete: ReferentialAction.SetNull);
        }
    }
}
