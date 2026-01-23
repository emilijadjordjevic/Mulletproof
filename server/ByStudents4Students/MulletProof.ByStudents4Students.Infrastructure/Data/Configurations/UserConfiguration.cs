using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UserConfiguration : IEntityTypeConfiguration<User>
    {
        public void Configure(EntityTypeBuilder<User> builder)
        {
            builder.ToTable("users");

            builder.HasKey(u => u.Id);

            builder.Property(u => u.Gender)
                .HasConversion<string>();

            builder.Property(u => u.FirstName)
                .HasMaxLength(50);

            builder.Property(u => u.LastName)
                .HasMaxLength(50);

            builder.Property(u => u.Email)
                .IsRequired()
                .HasMaxLength(255);

            builder.HasIndex(u => u.Email).IsUnique();

            builder.Property(u => u.Username)
                .HasMaxLength(100);

            builder.Property(u => u.EmailConfirmed)
                .IsRequired()
                .HasDefaultValue(false);

            builder.HasIndex(u => u.Username).IsUnique();

            builder.Property(u => u.PasswordHash);

            builder.Property(u => u.City);

            builder.Property(u => u.ProfileImageUrl)
                .HasMaxLength(500);

            builder.Property(u => u.CreatedAt)
                .HasDefaultValueSql("NOW()");

            builder.HasOne<University>()
                .WithMany()                 
                .HasForeignKey(u => u.UniversityId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.HasOne<Faculty>()
                .WithMany()
                .HasForeignKey(u => u.FacultyId)  
                .OnDelete(DeleteBehavior.SetNull);

            builder.HasOne<StudyProgram>()
                .WithMany()
                .HasForeignKey(u => u.StudyProgramId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.HasOne<StudyYear>()
                .WithMany()
                .HasForeignKey(u => u.StudyYearId)
                .OnDelete(DeleteBehavior.SetNull);

            builder.HasMany(u => u.UserOptions)
                .WithOne(uo => uo.User)          
                .HasForeignKey(uo => uo.UserId) 
                .OnDelete(DeleteBehavior.Cascade);

            builder.Property(u => u.Latitude).IsRequired(false);
            builder.Property(u => u.Longitude).IsRequired(false);
            builder.Property(u => u.LocationAccuracyMeters).IsRequired(false);

            builder.Property(u => u.LocationSource)
                .HasConversion<int>()
                .IsRequired(false);

            builder.Property(u => u.LocationUpdatedAt)
                .IsRequired(false);

            builder.Property(u => u.IsLocationVisible)
                .IsRequired()
                .HasDefaultValue(false);

            var pmfKgFacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111");
            var infProgId = Guid.Parse("7280D630-EA3B-487A-8FCC-F119FB9B5E89");

            var oas1 = Guid.Parse("11111111-1111-1111-1111-111111111111");
            var oas2 = Guid.Parse("11111111-1111-1111-1111-111111111112");
            var oas3 = Guid.Parse("11111111-1111-1111-1111-111111111113");
            var oas4 = Guid.Parse("11111111-1111-1111-1111-111111111114");

            builder.HasData(
                new User
                {
                    Id = Guid.Parse("AAAAAAAA-AAAA-AAAA-AAAA-AAAAAAAAAAAA"),
                    Email = "24-2021@pmf.kg.ac.rs",
                    FirstName = "Ana",
                    LastName = "Anić",
                    Username = "ana21",
                    FacultyId = pmfKgFacultyId,
                    StudyProgramId = infProgId,
                    StudyYearId = oas1,
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("BBBBBBBB-BBBB-BBBB-BBBB-BBBBBBBBBBBB"),
                    Email = "23-2020@pmf.kg.ac.rs",
                    FirstName = "Boris",
                    LastName = "Borić",
                    Username = "boris20",
                    FacultyId = pmfKgFacultyId,
                    StudyProgramId = infProgId,
                    StudyYearId = oas2,
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("CCCCCCCC-CCCC-CCCC-CCCC-CCCCCCCCCCCC"),
                    Email = "20-2019@pmf.kg.ac.rs",
                    FirstName = "Ceca",
                    LastName = "Cvetković",
                    Username = "ceca19",
                    FacultyId = pmfKgFacultyId,
                    StudyProgramId = infProgId,
                    StudyYearId = oas3,
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("DDDDDDDD-DDDD-DDDD-DDDD-DDDDDDDDDDDD"),
                    Email = "12-2022@pmf.kg.ac.rs",
                    FirstName = "Dusan",
                    LastName = "Djordjević",
                    Username = "dusan22",
                    FacultyId = pmfKgFacultyId,
                    StudyProgramId = infProgId,
                    StudyYearId = oas1,
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("34e2492b-1008-4192-acd3-dcd371a6e295"),
                    Email = "49-2022@pmf.kg.ac.rs",
                    FirstName = "Emilija",
                    LastName = "Djordjevic",
                    Username = "emily",
                    FacultyId = pmfKgFacultyId,
                    StudyProgramId = infProgId,
                    StudyYearId = oas4,
                    EmailConfirmed = true
                },
                new User
                {
                    Id = Guid.Parse("cf7475d9-6dd2-4903-837a-5238233b933d"),
                    FirstName = "Marko",
                    LastName = "Petrović",
                    Email = "marko.petrovic@pmf.kg.ac.rs",
                    Username = "markop",
                    City = "Kragujevac",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                    StudyYearId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    EmailConfirmed = true
                },
                new User
                {
                    Id = Guid.Parse("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"),
                    FirstName = "Ana",
                    LastName = "Ilić",
                    Email = "ana.ilic@pmf.kg.ac.rs",
                    Username = "anai",
                    City = "Kragujevac",
                    Gender = Gender.Female,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                    StudyYearId = Guid.Parse("11111111-1111-1111-1111-111111111112"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("ae7eb9dc-a173-4389-8370-0c90c9c06053"),
                    FirstName = "Nikola",
                    LastName = "Jovanović",
                    Email = "nikola.jovanovic@pmf.kg.ac.rs",
                    Username = "nikolaj",
                    City = "Kragujevac",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                    StudyYearId = Guid.Parse("11111111-1111-1111-1111-111111111113"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"),
                    FirstName = "Milica",
                    LastName = "Stojanović",
                    Email = "milica.stojanovic@pmf.kg.ac.rs",
                    Username = "milicas",
                    City = "Kragujevac",
                    Gender = Gender.Female,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                    StudyYearId = Guid.Parse("11111111-1111-1111-1111-111111111114"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("81916c08-a954-4742-9b7b-71022716fcde"),
                    FirstName = "Alex",
                    LastName = "Kovačević",
                    Email = "alex.kovacevic@pmf.kg.ac.rs",
                    Username = "alexk",
                    City = "Kragujevac",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("88888888-1111-2222-3333-444444444444"),
                    StudyYearId = Guid.Parse("22222222-2222-2222-2222-222222222221"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("ffa2c273-9452-473c-9f42-18ae796d1ff8"),
                    FirstName = "Stefan",
                    LastName = "Radović",
                    Email = "stefan.radovic@pmf.kg.ac.rs",
                    Username = "stefanr",
                    City = "Kragujevac",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = Guid.Parse("99999999-1111-2222-3333-555555555555"),
                    StudyYearId = Guid.Parse("33333333-3333-3333-3333-333333333331"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("34e2492b-1008-4192-acd3-dcd371a6e292"),
                    FirstName = "Marko",
                    LastName = "Jovanović",
                    Email = "marko.jovanovic@kg.ac.rs",
                    Username = "markoj",
                    City = "Beograd",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("a2a2a2a2-2222-2222-2222-a2a2a2a2a2a2"),
                    StudyProgramId = Guid.Parse("88888888-1111-2222-3333-444444444444"),
                    StudyYearId = Guid.Parse("22222222-2222-2222-2222-222222222222"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("94a307ed-2779-473b-981e-a69f612200cc"),
                    FirstName = "Ana",
                    LastName = "Petrović",
                    Email = "ana.petrovic@pmf.uns.ac.rs",
                    Username = "anap",
                    City = "Novi Sad",
                    Gender = Gender.Female,
                    FacultyId = Guid.Parse("bbbbbbb2-bbbb-bbbb-bbbb-bbbbbbbbbbbb"),
                    StudyProgramId = Guid.Parse("7280d630-ea3b-487a-8fcc-f119fb9b5e89"),
                    StudyYearId = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("010c759a-de85-4902-981b-08612804e01c"),
                    FirstName = "Jelena",
                    LastName = "Marković",
                    Email = "jelena.markovic@pmf.kg.ac.rs",
                    Username = "jelenam",
                    City = "Kragujevac",
                    Gender = Gender.Female,
                    FacultyId = Guid.Parse("22222222-2222-2222-2222-222222222222"),
                    StudyProgramId = Guid.Parse("88888888-1111-2222-3333-444444444444"),
                    StudyYearId = Guid.Parse("22222222-2222-2222-2222-222222222222"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("4a649fb1-a4e8-440a-a5a4-9e87392778fc"),
                    FirstName = "Nikola",
                    LastName = "Stojanović",
                    Email = "nikola.stojanovic@etf.bg.ac.rs",
                    Username = "nikolas",
                    City = "Beograd",
                    Gender = Gender.Male,
                    FacultyId = Guid.Parse("aaaaaaa1-aaaa-aaaa-aaaa-aaaaaaaaaaaa"),
                    StudyProgramId = Guid.Parse("99999999-1111-2222-3333-555555555555"),
                    StudyYearId = Guid.Parse("33333333-3333-3333-3333-333333333331"),
                    EmailConfirmed = true
                },

                new User
                {
                    Id = Guid.Parse("a32dcf6b-617c-45c5-b566-48c0c2b805cd"),
                    FirstName = "Ivana",
                    LastName = "Lukić",
                    Email = "ivana.lukic@ftn.bg.ac.rs",
                    Username = "ivanalu",
                    City = "Novi Sad",
                    Gender = Gender.Female,
                    FacultyId = Guid.Parse("a4a4a4a4-4444-4444-4444-a4a4a4a4a4a4"),
                    StudyProgramId = Guid.Parse("88888888-1111-2222-3333-444444444444"),
                    StudyYearId = Guid.Parse("22222222-2222-2222-2222-222222222222"),
                    EmailConfirmed = true
                }
            );
            
            builder
                .Property(u => u.Status)
                .HasConversion<int>()
                .IsRequired();

            builder
                .Property(u => u.StatusUpdatedAt)
                .IsRequired(false);
        }
    }
}