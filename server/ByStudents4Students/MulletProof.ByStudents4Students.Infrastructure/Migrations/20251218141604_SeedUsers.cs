using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace MulletProof.ByStudents4Students.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class SeedUsers : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.InsertData(
                   table: "Users",
                   columns: new[]
                   {
                        "Id",
                        "FirstName",
                        "LastName",
                        "Email",
                        "Username",
                        "PasswordHash",
                        "CreatedAt",
                        "ProfileImageUrl",
                        "EmailConfirmed",
                        "Gender",
                        "City",
                        "UniversityId",
                        "FacultyId",
                        "StudyProgramId",
                        "StudyYearId"
                   },
                   values: new object[,]
                   {
                        {
                            Guid.Parse("cf7475d9-6dd2-4903-837a-5238233b933d"),
                            "Marko","Petrović","marko.petrovic@pmf.kg.ac.rs","markop",
                            "$2a$11$hash1",
                            DateTimeOffset.Parse("2025-12-16 11:43:46.092253+01"),
                            null,true,"Male","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111")
                        },
                        {
                            Guid.Parse("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"),
                            "Ana","Ilić","ana.ilic@pmf.kg.ac.rs","anai",
                            "$2a$11$hash2",
                            DateTimeOffset.Parse("2025-12-16 11:44:08.739824+01"),
                            null,true,"Female","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                            Guid.Parse("11111111-1111-1111-1111-111111111112")
                        },
                        {
                            Guid.Parse("ae7eb9dc-a173-4389-8370-0c90c9c06053"),
                            "Nikola","Jovanović","nikola.jovanovic@pmf.kg.ac.rs","nikolaj",
                            "$2a$11$hash3",
                            DateTimeOffset.Parse("2025-12-16 11:44:08.739824+01"),
                            null,true,"Male","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                            Guid.Parse("11111111-1111-1111-1111-111111111113")
                        },
                        {
                            Guid.Parse("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"),
                            "Milica","Stojanović","milica.stojanovic@pmf.kg.ac.rs","milicas",
                            "$2a$11$hash4",
                            DateTimeOffset.Parse("2025-12-16 11:44:08.739824+01"),
                            null,true,"Female","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                            Guid.Parse("11111111-1111-1111-1111-111111111114")
                        },
                        {
                            Guid.Parse("81916c08-a954-4742-9b7b-71022716fcde"),
                            "Alex","Kovačević","alex.kovacevic@pmf.kg.ac.rs","alexk",
                            "$2a$11$hash5",
                            DateTimeOffset.Parse("2025-12-16 11:44:08.739824+01"),
                            null,true,"Male","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("88888888-1111-2222-3333-444444444444"),
                            Guid.Parse("22222222-2222-2222-2222-222222222221")
                        },
                        {
                            Guid.Parse("ffa2c273-9452-473c-9f42-18ae796d1ff8"),
                            "Stefan","Radović","stefan.radovic@pmf.kg.ac.rs","stefanr",
                            "$2a$11$hash6",
                            DateTimeOffset.Parse("2025-12-16 11:44:08.739824+01"),
                            null,true,"Male","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111"),
                            Guid.Parse("99999999-1111-2222-3333-555555555555"),
                            Guid.Parse("33333333-3333-3333-3333-333333333331")
                        },
                        {
                            Guid.Parse("34e2492b-1008-4192-acd3-dcd371a6e295"),
                            "Marko","Jovanović","marko.jovanovic@kg.ac.rs","markoj",
                            "$2a$11$hash1",
                            DateTimeOffset.Parse("2025-12-16 11:51:48.280299+01"),
                            null,true,"Male","Beograd",
                            Guid.Parse("867c90c5-9187-44ce-809a-c50ce854b3b7"),
                            Guid.Parse("a2a2a2a2-2222-2222-2222-a2a2a2a2a2a2"),
                            Guid.Parse("88888888-1111-2222-3333-444444444444"),
                            Guid.Parse("22222222-2222-2222-2222-222222222222")
                        },
                        {
                            Guid.Parse("94a307ed-2779-473b-981e-a69f612200cc"),
                            "Ana","Petrović","ana.petrovic@pmf.uns.ac.rs","anap",
                            "$2a$11$hash2",
                            DateTimeOffset.Parse("2025-12-16 11:51:48.280299+01"),
                            null,true,"Female","Novi Sad",
                            Guid.Parse("99f90973-c929-4f35-9d2d-f2cf3913bba4"),
                            Guid.Parse("bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbbb"),
                            Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                            Guid.Parse("11111111-1111-1111-1111-111111111111")
                        },
                        {
                            Guid.Parse("010c759a-de85-4902-981b-08612804e01c"),
                            "Jelena","Marković","jelena.markovic@pmf.kg.ac.rs","jelenam",
                            "$2a$11$hash3",
                            DateTimeOffset.Parse("2025-12-16 11:51:48.280299+01"),
                            null,true,"Female","Kragujevac",
                            Guid.Parse("97795f66-dc41-4622-8c01-050cf3590fa9"),
                            Guid.Parse("22222222-2222-2222-2222-222222222222"),
                            Guid.Parse("88888888-1111-2222-3333-444444444444"),
                            Guid.Parse("22222222-2222-2222-2222-222222222222")
                        },
                        {
                            Guid.Parse("4a649fb1-a4e8-440a-a5a4-9e87392778fc"),
                            "Nikola","Stojanović","nikola.stojanovic@etf.bg.ac.rs","nikolas",
                            "$2a$11$hash4",
                            DateTimeOffset.Parse("2025-12-16 11:51:48.280299+01"),
                            null,true,"Male","Beograd",
                            Guid.Parse("867c90c5-9187-44ce-809a-c50ce854b3b7"),
                            Guid.Parse("aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                            Guid.Parse("99999999-1111-2222-3333-555555555555"),
                            Guid.Parse("33333333-3333-3333-3333-333333333331")
                        },
                        {
                            Guid.Parse("a32dcf6b-617c-45c5-b566-48c0c2b805cd"),
                            "Ivana","Lukić","ivana.lukic@ftn.bg.ac.rs","ivanalu",
                            "$2a$11$hash5",
                            DateTimeOffset.Parse("2025-12-16 11:51:48.280299+01"),
                            null,true,"Female","Novi Sad",
                            Guid.Parse("867c90c5-9187-44ce-809a-c50ce854b3b7"),
                            Guid.Parse("a4a4a4a4-4444-4444-4444-a4a4a4a4a4a4"),
                            Guid.Parse("88888888-1111-2222-3333-444444444444"),
                            Guid.Parse("22222222-2222-2222-2222-222222222222")
                        }
                   }
               );
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DeleteData(
                table: "Users",
                keyColumn: "Id",
                keyValues: new object[]
                {
                        Guid.Parse("cf7475d9-6dd2-4903-837a-5238233b933d"),
                        Guid.Parse("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"),
                        Guid.Parse("ae7eb9dc-a173-4389-8370-0c90c9c06053"),
                        Guid.Parse("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"),
                        Guid.Parse("81916c08-a954-4742-9b7b-71022716fcde"),
                        Guid.Parse("ffa2c273-9452-473c-9f42-18ae796d1ff8"),
                        Guid.Parse("34e2492b-1008-4192-acd3-dcd371a6e295"),
                        Guid.Parse("94a307ed-2779-473b-981e-a69f612200cc"),
                        Guid.Parse("010c759a-de85-4902-981b-08612804e01c"),
                        Guid.Parse("4a649fb1-a4e8-440a-a5a4-9e87392778fc"),
                        Guid.Parse("a32dcf6b-617c-45c5-b566-48c0c2b805cd")
                }
            );
        }
    }
}
