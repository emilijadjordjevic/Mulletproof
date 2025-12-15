using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UniversityConfiguration : IEntityTypeConfiguration<University>
    {
        public void Configure(EntityTypeBuilder<University> builder)
        {
            builder.ToTable("universities");

            builder.HasKey( u => u.Id );

            builder.Property(u => u.Name)
                .IsRequired();

            builder.HasIndex( u => u.Name )
                .IsUnique();

            builder.HasMany( u => u.Faculties )
                .WithOne(f => f.University)
                .HasForeignKey(f => f.UniversityId)
                .OnDelete(DeleteBehavior.Restrict);


            var ubId = Guid.Parse("867C90C5-9187-44CE-809A-C50CE854B3B7");
            var unsId = Guid.Parse("99F90973-C929-4F35-9D2D-F2CF3913BBA4");
            var uniId = Guid.Parse("79B22FC5-3D0C-481C-A176-5DD3C260AEC5"); // Niš
            var ukgId = Guid.Parse("97795F66-DC41-4622-8C01-050CF3590FA9");
            var uprId = Guid.Parse("EA9D1A2C-E179-4EFD-AF3D-32EB3A833B20");
            var kpuId = Guid.Parse("35D854E8-2A71-4DB4-9CE4-2AD5C6AB2E16");
            var uoId = Guid.Parse("3CAD6A5E-8E83-4EB9-9156-E0B2479651D0");
            var dunpId = Guid.Parse("1FB9FC64-7024-4FA7-B107-78AB7049905A");

            builder.HasData(
                new University { Id = ubId, Name = "Univerzitet u Beogradu" },
                new University { Id = unsId, Name = "Univerzitet u Novom Sadu" },
                new University { Id = uniId, Name = "Univerzitet u Nišu" },
                new University { Id = ukgId, Name = "Univerzitet u Kragujevcu" },
                new University { Id = uprId, Name = "Univerzitet u Prištini" },
                new University { Id = kpuId, Name = "Kriminalističko-policijski univerzitet" },
                new University { Id = uoId, Name = "Univerzitet odbrane" },
                new University { Id = dunpId, Name = "Državni univerzitet u Novom Pazaru" }
            );
        }
    }
}