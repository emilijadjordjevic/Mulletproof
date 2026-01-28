using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using MulletProof.ByStudents4Students.Domain.Entities.Users.Enum;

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

            builder.Property(u => u.FirstName).HasMaxLength(50);
            builder.Property(u => u.LastName).HasMaxLength(50);

            builder.Property(u => u.Email)
                .IsRequired()
                .HasMaxLength(255);

            builder.HasIndex(u => u.Email).IsUnique();

            builder.Property(u => u.Username).HasMaxLength(100);
            builder.HasIndex(u => u.Username).IsUnique();

            builder.Property(u => u.EmailConfirmed)
                .IsRequired()
                .HasDefaultValue(false);

            builder.Property(u => u.PasswordHash).IsRequired(false);
            builder.Property(u => u.City).IsRequired(false);

            builder.Property(u => u.ProfileImageUrl)
                .HasMaxLength(500)
                .IsRequired(false);

            builder.Property(u => u.CreatedAt)
                .HasDefaultValueSql("NOW()");

            builder.Property(u => u.Latitude).IsRequired(false);
            builder.Property(u => u.Longitude).IsRequired(false);
            builder.Property(u => u.LocationAccuracyMeters).IsRequired(false);

            builder.Property(u => u.LocationSource)
                .HasConversion<int>()
                .IsRequired(false);

            builder.Property(u => u.LocationUpdatedAt).IsRequired(false);

            builder.Property(u => u.IsLocationVisible)
                .IsRequired()
                .HasDefaultValue(false);

            builder.Property(u => u.Status)
                .HasConversion<int>()
                .IsRequired();

            builder.Property(u => u.StatusUpdatedAt)
                .IsRequired(false);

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

            builder.Property(u => u.PresenceStatus)
                 .HasConversion<int>()
                 .IsRequired()
                 .HasDefaultValue(UserPresenceStatus.Offline);


            builder.Property(u => u.LastSeenAt)
                .IsRequired(false);

            builder.Property(u => u.PresenceUpdatedAt)
                .IsRequired(false);

            var pmfKgFacultyId = Guid.Parse("11111111-1111-1111-1111-111111111111");
            var infProgId = Guid.Parse("7280D630-EA3B-487A-8FCC-F119FB9B5E89");

            var oas1 = Guid.Parse("11111111-1111-1111-1111-111111111111");
            var oas2 = Guid.Parse("11111111-1111-1111-1111-111111111112");
            var oas3 = Guid.Parse("11111111-1111-1111-1111-111111111113");
            var oas4 = Guid.Parse("11111111-1111-1111-1111-111111111114");

            builder.HasData(
                CreateUser("AAAAAAAA-AAAA-AAAA-AAAA-AAAAAAAAAAAA", "24-2021@pmf.kg.ac.rs", "Ana", "Anić", "ana21", pmfKgFacultyId, infProgId, oas1),
                CreateUser("BBBBBBBB-BBBB-BBBB-BBBB-BBBBBBBBBBBB", "23-2020@pmf.kg.ac.rs", "Boris", "Borić", "boris20", pmfKgFacultyId, infProgId, oas2),
                CreateUser("CCCCCCCC-CCCC-CCCC-CCCC-CCCCCCCCCCCC", "20-2019@pmf.kg.ac.rs", "Ceca", "Cvetković", "ceca19", pmfKgFacultyId, infProgId, oas3),
                CreateUser("DDDDDDDD-DDDD-DDDD-DDDD-DDDDDDDDDDDD", "12-2022@pmf.kg.ac.rs", "Dusan", "Djordjević", "dusan22", pmfKgFacultyId, infProgId, oas1),
                CreateUser("34e2492b-1008-4192-acd3-dcd371a6e295", "49-2022@pmf.kg.ac.rs", "Emilija", "Djordjevic", "emily", pmfKgFacultyId, infProgId, oas4),
                CreateUser("cf7475d9-6dd2-4903-837a-5238233b933d", "marko.petrovic@pmf.kg.ac.rs", "Marko", "Petrović", "markop", pmfKgFacultyId, infProgId, oas1),
                CreateUser("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d", "ana.ilic@pmf.kg.ac.rs", "Ana", "Ilić", "anai", pmfKgFacultyId, infProgId, oas2),
                CreateUser("ae7eb9dc-a173-4389-8370-0c90c9c06053", "nikola.jovanovic@pmf.kg.ac.rs", "Nikola", "Jovanović", "nikolaj", pmfKgFacultyId, infProgId, oas3),
                CreateUser("1ec8965d-fbc3-4fc0-9a5b-51534861efd9", "milica.stojanovic@pmf.kg.ac.rs", "Milica", "Stojanović", "milicas", pmfKgFacultyId, infProgId, oas4),
                CreateUser("81916c08-a954-4742-9b7b-71022716fcde", "alex.kovacevic@pmf.kg.ac.rs", "Alex", "Kovačević", "alexk", pmfKgFacultyId, infProgId, oas1),
                CreateUser("ffa2c273-9452-473c-9f42-18ae796d1ff8", "stefan.radovic@pmf.kg.ac.rs", "Stefan", "Radović", "stefanr", pmfKgFacultyId, infProgId, oas2),
                CreateUser("34e2492b-1008-4192-acd3-dcd371a6e292", "marko.jovanovic@kg.ac.rs", "Marko", "Jovanović", "markoj", pmfKgFacultyId, infProgId, oas1),
                CreateUser("94a307ed-2779-473b-981e-a69f612200cc", "ana.petrovic@pmf.uns.ac.rs", "Ana", "Petrović", "anap", pmfKgFacultyId, infProgId, oas2),
                CreateUser("010c759a-de85-4902-981b-08612804e01c", "jelena.markovic@pmf.kg.ac.rs", "Jelena", "Marković", "jelenam", pmfKgFacultyId, infProgId, oas3),
                CreateUser("4a649fb1-a4e8-440a-a5a4-9e87392778fc", "nikola.stojanovic@etf.bg.ac.rs", "Nikola", "Stojanović", "nikolas", pmfKgFacultyId, infProgId, oas4),
                CreateUser("a32dcf6b-617c-45c5-b566-48c0c2b805cd", "ivana.lukic@ftn.bg.ac.rs", "Ivana", "Lukić", "ivanalu", pmfKgFacultyId, infProgId, oas1)
            );
        }

        private static User CreateUser(
            string id,
            string email,
            string firstName,
            string lastName,
            string username,
            Guid facultyId,
            Guid studyProgramId,
            Guid studyYearId)
        {
            return new User
            {
                Id = Guid.Parse(id),
                Email = email,
                FirstName = firstName,
                LastName = lastName,
                Username = username,
                FacultyId = facultyId,
                StudyProgramId = studyProgramId,
                StudyYearId = studyYearId,
                EmailConfirmed = true,

                PasswordHash = "",
                CreatedAt = DateTime.UtcNow,
                Status = UserStatus.AvailableForStudying,
                StatusUpdatedAt = null,

                IsLocationVisible = false,
                Latitude = null,
                Longitude = null,
                LocationAccuracyMeters = null,
                LocationSource = null,
                LocationUpdatedAt = null,
                ProfileImageUrl = null,
                UniversityId = null,

                PresenceStatus = UserPresenceStatus.Offline,
                PresenceUpdatedAt = null,
                LastSeenAt = null
            };
        }
    }
}
