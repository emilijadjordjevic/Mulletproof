using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.University;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class StudyYearConfiguration : IEntityTypeConfiguration<StudyYear>
    {
        public void Configure(EntityTypeBuilder<StudyYear> builder)
        {
            builder.ToTable("study_years");

            builder.HasKey(y => y.Id);

            builder.Property(y => y.Code)
                .IsRequired()
                .HasMaxLength(20);

            builder.Property(y => y.YearNumber)
                .IsRequired();

            builder.Property(y => y.Level)
                .IsRequired()
                .HasConversion<string>();

            builder.HasOne(y => y.StudyProgram)
                .WithMany(sp => sp.Years)
                .HasForeignKey(y => y.StudyProgramId)
                .OnDelete(DeleteBehavior.Cascade);
        }
    }
}