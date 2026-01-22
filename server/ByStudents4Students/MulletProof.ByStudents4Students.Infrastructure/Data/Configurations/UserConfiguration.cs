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