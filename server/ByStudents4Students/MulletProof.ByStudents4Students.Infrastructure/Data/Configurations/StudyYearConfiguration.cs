using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;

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

            var infProg = Guid.Parse("7280D630-EA3B-487A-8FCC-F119FB9B5E89");
            var infMasId = Guid.Parse("88888888-1111-2222-3333-444444444444");
            var infDasId = Guid.Parse("99999999-1111-2222-3333-555555555555");

            builder.HasData(
                new StudyYear
                {
                    Id = Guid.Parse("11111111-1111-1111-1111-111111111111"),
                    StudyProgramId = infProg,
                    Code = "OAS-1",
                    YearNumber = 1,
                    Level = StudyLevel.OAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("11111111-1111-1111-1111-111111111112"),
                    StudyProgramId = infProg,
                    Code = "OAS-2",
                    YearNumber = 2,
                    Level = StudyLevel.OAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("11111111-1111-1111-1111-111111111113"),
                    StudyProgramId = infProg,
                    Code = "OAS-3",
                    YearNumber = 3,
                    Level = StudyLevel.OAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("11111111-1111-1111-1111-111111111114"),
                    StudyProgramId = infProg,
                    Code = "OAS-4",
                    YearNumber = 4,
                    Level = StudyLevel.OAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("22222222-2222-2222-2222-222222222221"),
                    StudyProgramId = infMasId,
                    Code = "MAS-1",
                    YearNumber = 1,
                    Level = StudyLevel.MAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("22222222-2222-2222-2222-222222222222"),
                    StudyProgramId = infMasId,
                    Code = "MAS-2",
                    YearNumber = 2,
                    Level = StudyLevel.MAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("33333333-3333-3333-3333-333333333331"),
                    StudyProgramId = infDasId,
                    Code = "DAS-1",
                    YearNumber = 1,
                    Level = StudyLevel.DAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("33333333-3333-3333-3333-333333333332"),
                    StudyProgramId = infDasId,
                    Code = "DAS-2",
                    YearNumber = 2,
                    Level = StudyLevel.DAS
                },
                new StudyYear
                {
                    Id = Guid.Parse("33333333-3333-3333-3333-333333333333"),
                    StudyProgramId = infDasId,
                    Code = "DAS-3",
                    YearNumber = 3,
                    Level = StudyLevel.DAS
                }
            );
        }
    }
}