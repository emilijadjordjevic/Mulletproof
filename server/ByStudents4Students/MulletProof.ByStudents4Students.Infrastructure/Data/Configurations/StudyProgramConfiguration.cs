using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class StudyProgramConfiguration : IEntityTypeConfiguration<StudyProgram>
    {
        public void Configure(EntityTypeBuilder<StudyProgram> builder)
        {
            builder.ToTable("study_programs");

            builder.Property(sp => sp.Name);

            builder.HasIndex(sp => sp.Name)
                .IsUnique();

            builder.HasOne(sp => sp.Faculty)
                .WithMany(f => f.StudyPrograms)
                .HasForeignKey(sp => sp.FacultyId)
                .OnDelete(DeleteBehavior.Restrict);

            builder.HasMany(sp => sp.Years)
                .WithOne(y => y.StudyProgram)
                .HasForeignKey(y => y.StudyProgramId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}