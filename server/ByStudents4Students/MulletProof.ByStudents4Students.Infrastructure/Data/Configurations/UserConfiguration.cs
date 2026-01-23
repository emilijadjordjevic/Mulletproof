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
                CreateUser("34e2492b-1008-4192-acd3-dcd371a6e295", "49-2022@pmf.kg.ac.rs", "Emilija", "Djordjevic", "emily", pmfKgFacultyId, infProgId, oas4)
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
                UniversityId = null
            };
        }
    }
}
