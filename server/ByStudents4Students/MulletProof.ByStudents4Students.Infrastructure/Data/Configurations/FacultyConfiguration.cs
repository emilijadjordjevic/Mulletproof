using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class FacultyConfiguration : IEntityTypeConfiguration<Faculty>
    {
        public void Configure(EntityTypeBuilder<Faculty> builder)
        {
            builder.ToTable("faculties");

            builder.HasKey(u => u.Id);

            builder.Property(u => u.Name);

            builder.HasIndex(u => u.Name)
                .IsUnique();

            builder.HasMany(f => f.StudyPrograms)
                .WithOne()
                .HasForeignKey(sp => sp.FacultyId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}