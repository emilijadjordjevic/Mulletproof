using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;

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

            //builder.HasMany(sp => sp.Years)
            //    .WithOne(y => y.StudyProgram)
            //    .HasForeignKey(y => y.StudyProgramId)
            //    .OnDelete(DeleteBehavior.Restrict);

            var fKgId = Guid.Parse("11111111-1111-1111-1111-111111111111");


            var infProg = Guid.Parse("7280D630-EA3B-487A-8FCC-F119FB9B5E89");
            var infMasId = Guid.Parse("88888888-1111-2222-3333-444444444444");
            var infDasId = Guid.Parse("99999999-1111-2222-3333-555555555555");

            builder.HasData(
                new StudyProgram
                {
                    Id = infProg,
                    Name = "Informatika",
                    FacultyId = fKgId
                },
                new StudyProgram
                {
                    Id = infMasId,
                    Name = "Informatika (MAS)",
                    FacultyId = fKgId
                },
                new StudyProgram
                {
                    Id = infDasId,
                    Name = "Informatika (DAS)",
                    FacultyId = fKgId
                }
            );
        }
    }
}