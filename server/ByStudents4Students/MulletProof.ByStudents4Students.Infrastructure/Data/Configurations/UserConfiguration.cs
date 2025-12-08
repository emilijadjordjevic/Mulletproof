using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.University;
using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UserConfiguration : IEntityTypeConfiguration<User>
    {
        public void Configure(EntityTypeBuilder<User> builder)
        {
            builder.HasKey(u => u.Id);

            builder.Property(u => u.Gender)
                .IsRequired()
                .HasConversion<string>();

            builder.Property(u => u.FirstName)
                .IsRequired()
                .HasMaxLength(50);

            builder.Property(u => u.LastName)
                .IsRequired()
                .HasMaxLength(50);

            builder.Property(u => u.Email)
                .IsRequired()
                .HasMaxLength(255);

            builder.HasIndex(u => u.Email).IsUnique();

            builder.Property(u => u.Username)
                .IsRequired()
                .HasMaxLength(100);

            builder.HasIndex(u => u.Username).IsUnique();

            builder.Property(u => u.PasswordHash);

            builder.Property(u => u.ProfileImageUrl)
                .HasMaxLength(500);

            builder.Property(u => u.CreatedAt)
                .IsRequired();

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
        }
    }
}