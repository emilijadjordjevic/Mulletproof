using System;
using Microsoft.EntityFrameworkCore.Migrations;
using Npgsql.EntityFrameworkCore.PostgreSQL.Metadata;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace MulletProof.ByStudents4Students.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class InitialMigration : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.CreateTable(
                name: "Category",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "character varying(50)", maxLength: 50, nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Category", x => x.Id);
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
                name: "Options",
                columns: table => new
                {
                    Id = table.Column<int>(type: "integer", nullable: false)
                        .Annotation("Npgsql:ValueGenerationStrategy", NpgsqlValueGenerationStrategy.IdentityByDefaultColumn),
                    Name = table.Column<string>(type: "character varying(100)", maxLength: 100, nullable: false),
                    CategoryId = table.Column<int>(type: "integer", nullable: false)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Options", x => x.Id);
                    table.ForeignKey(
                        name: "FK_Options_Category_CategoryId",
                        column: x => x.CategoryId,
                        principalTable: "Category",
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
                name: "Users",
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
                    StudyYearId = table.Column<Guid>(type: "uuid", nullable: true)
                },
                constraints: table =>
                {
                    table.PrimaryKey("PK_Users", x => x.Id);
                    table.ForeignKey(
                        name: "FK_Users_faculties_FacultyId",
                        column: x => x.FacultyId,
                        principalTable: "faculties",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_Users_study_programs_StudyProgramId",
                        column: x => x.StudyProgramId,
                        principalTable: "study_programs",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_Users_study_years_StudyYearId",
                        column: x => x.StudyYearId,
                        principalTable: "study_years",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.SetNull);
                    table.ForeignKey(
                        name: "FK_Users_universities_UniversityId",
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
                        name: "FK_EmailVerificationTokens_Users_UserId",
                        column: x => x.UserId,
                        principalTable: "Users",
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
                        name: "FK_user_options_Options_OptionId",
                        column: x => x.OptionId,
                        principalTable: "Options",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
                    table.ForeignKey(
                        name: "FK_user_options_Users_UserId",
                        column: x => x.UserId,
                        principalTable: "Users",
                        principalColumn: "Id",
                        onDelete: ReferentialAction.Cascade);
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
                table: "study_programs",
                columns: new[] { "Id", "FacultyId", "Name" },
                values: new object[,]
                {
                    { new Guid("7280d630-ea3b-487a-8fcc-f119fb9b5e89"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika" },
                    { new Guid("88888888-1111-2222-3333-444444444444"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika (MAS)" },
                    { new Guid("99999999-1111-2222-3333-555555555555"), new Guid("11111111-1111-1111-1111-111111111111"), "Informatika (DAS)" }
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

            migrationBuilder.CreateIndex(
                name: "IX_EmailVerificationTokens_UserId",
                table: "EmailVerificationTokens",
                column: "UserId");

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
                name: "IX_Options_CategoryId",
                table: "Options",
                column: "CategoryId");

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
                name: "IX_user_options_OptionId",
                table: "user_options",
                column: "OptionId");

            migrationBuilder.CreateIndex(
                name: "IX_Users_Email",
                table: "Users",
                column: "Email",
                unique: true);

            migrationBuilder.CreateIndex(
                name: "IX_Users_FacultyId",
                table: "Users",
                column: "FacultyId");

            migrationBuilder.CreateIndex(
                name: "IX_Users_StudyProgramId",
                table: "Users",
                column: "StudyProgramId");

            migrationBuilder.CreateIndex(
                name: "IX_Users_StudyYearId",
                table: "Users",
                column: "StudyYearId");

            migrationBuilder.CreateIndex(
                name: "IX_Users_UniversityId",
                table: "Users",
                column: "UniversityId");

            migrationBuilder.CreateIndex(
                name: "IX_Users_Username",
                table: "Users",
                column: "Username",
                unique: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropTable(
                name: "EmailVerificationTokens");

            migrationBuilder.DropTable(
                name: "user_options");

            migrationBuilder.DropTable(
                name: "Options");

            migrationBuilder.DropTable(
                name: "Users");

            migrationBuilder.DropTable(
                name: "Category");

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
