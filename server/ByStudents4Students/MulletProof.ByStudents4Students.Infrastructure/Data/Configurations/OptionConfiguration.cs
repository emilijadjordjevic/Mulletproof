using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class OptionConfiguration : IEntityTypeConfiguration<Option>
    {
        private static readonly string folderPath = "uploads/aktivnosti";

        public void Configure(EntityTypeBuilder<Option> builder)
        {
            builder.ToTable("options");

            builder.HasKey(o => o.Id);

            builder.Property(o => o.Name)
                .IsRequired()
                .HasMaxLength(100);

            builder.Property(o => o.CategoryId)
                .IsRequired();

            builder.HasData(
                new Option { Id = 1, Name = "Učenje", ImageUrl = $"{folderPath}/ucenje.svg", CategoryId = 1 },
                new Option { Id = 2, Name = "Projekti", ImageUrl = $"{folderPath}/projekti.svg", CategoryId = 1 },
                new Option { Id = 3, Name = "Kafa", ImageUrl = $"{folderPath}/kafa.svg", CategoryId = 1 },
                new Option { Id = 4, Name = "Bioskop", ImageUrl = $"{folderPath}/bioskop.svg", CategoryId = 1 },
                new Option { Id = 5, Name = "Sport", ImageUrl = $"{folderPath}/sport.svg", CategoryId = 1 },
                new Option { Id = 6, Name = "Muzika", ImageUrl = $"{folderPath}/muzika.svg", CategoryId = 1 },
                new Option { Id = 7, Name = "Shopping", ImageUrl = $"{folderPath}/shopping.svg", CategoryId = 1 },
                new Option { Id = 8, Name = "Restoran", ImageUrl = $"{folderPath}/restoran.svg", CategoryId = 1 },
                new Option { Id = 9, Name = "Igrice", ImageUrl = $"{folderPath}/igrice.svg", CategoryId = 1 },

                new Option { Id = 10, Name = "Matematika", ImageUrl = $"{folderPath}/matematika.svg", CategoryId = 2 },
                new Option { Id = 11, Name = "Informatika", ImageUrl = $"{folderPath}/informatika.svg", CategoryId = 2 },
                new Option { Id = 12, Name = "Programiranje", ImageUrl = $"{folderPath}/programiranje.svg", CategoryId = 2 },
                new Option { Id = 13, Name = "Ekonomija", ImageUrl = $"{folderPath}/ekonomija.svg", CategoryId = 2 },
                new Option { Id = 14, Name = "Medicina", ImageUrl = $"{folderPath}/medicina.svg", CategoryId = 2 },
                new Option { Id = 15, Name = "Hemija", ImageUrl = $"{folderPath}/hemija.svg", CategoryId = 2 },
                new Option { Id = 16, Name = "Pravo", ImageUrl = $"{folderPath}/pravo.svg", CategoryId = 2 },
                new Option { Id = 17, Name = "Umetnost", ImageUrl = $"{folderPath}/umetnost.svg", CategoryId = 2 },
                new Option { Id = 18, Name = "Geografija", ImageUrl = $"{folderPath}/geografija.svg", CategoryId = 2 },
                new Option { Id = 19, Name = "Fizika", ImageUrl = $"{folderPath}/fizika.svg", CategoryId = 2 },
                new Option { Id = 20, Name = "Jezici", ImageUrl = $"{folderPath}/jezici.svg", CategoryId = 2 },

                new Option { Id = 21, Name = "Mala grupa", ImageUrl = $"{folderPath}/mala_grupa.svg", CategoryId = 3 },
                new Option { Id = 22, Name = "Veća grupa", ImageUrl = $"{folderPath}/veca_grupa.svg", CategoryId = 3 },
                new Option { Id = 23, Name = "Online", ImageUrl = $"{folderPath}/online.svg", CategoryId = 3 },
                new Option { Id = 24, Name = "Uživo", ImageUrl = $"{folderPath}/uzivo.svg", CategoryId = 3 },
                new Option { Id = 25, Name = "1 na 1", ImageUrl = $"{folderPath}/1_na_1.svg", CategoryId = 3 },
                new Option { Id = 26, Name = "Tim", ImageUrl = $"{folderPath}/tim.svg", CategoryId = 3 },
                new Option { Id = 27, Name = "Hibridno", ImageUrl = $"{folderPath}/hibridno.svg", CategoryId = 3 },
                new Option { Id = 28, Name = "Radionica", ImageUrl = $"{folderPath}/radionica.svg", CategoryId = 3 }
            );
        }
    }
}
