using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.University;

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
                .WithOne()
                .HasForeignKey("UniversityId")
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}