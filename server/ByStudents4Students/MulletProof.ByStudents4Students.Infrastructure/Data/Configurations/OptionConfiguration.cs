using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Category;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class OptionConfiguration : IEntityTypeConfiguration<Option>
    {
        public void Configure(EntityTypeBuilder<Option> builder)
        {
            builder.ToTable("Options");

            builder.HasKey(o => o.Id);

            builder.Property(o => o.Name)
                .IsRequired()
                .HasMaxLength(100);

            builder.Property(o => o.CategoryId)
                .IsRequired();

            builder.HasData(
                new Option { Id = 1, Name = "Učenje", ImageUrl = "uploads/aktivnosti/ucenje.png", CategoryId = 1 },
                new Option { Id = 2, Name = "Projekti", ImageUrl = "uploads/aktivnosti/projekti.png", CategoryId = 1 },
                new Option { Id = 3, Name = "Kafa", ImageUrl = "uploads/aktivnosti/kafa.png", CategoryId = 1 },
                new Option { Id = 4, Name = "Bioskop", ImageUrl = "uploads/aktivnosti/bioskop.png", CategoryId = 1 },
                new Option { Id = 5, Name = "Sport", ImageUrl = "uploads/aktivnosti/sport.png", CategoryId = 1 },
                new Option { Id = 6, Name = "Muzika", ImageUrl = "uploads/aktivnosti/muzika.png", CategoryId = 1 },
                new Option { Id = 7, Name = "Shopping", ImageUrl = "uploads/aktivnosti/shopping.png", CategoryId = 1 },
                new Option { Id = 8, Name = "Restoran", ImageUrl = "uploads/aktivnosti/restoran.png", CategoryId = 1 },
                new Option { Id = 9, Name = "Igrice", ImageUrl = "uploads/aktivnosti/igrice.png", CategoryId = 1 },

                new Option { Id = 10, Name = "Matematika", ImageUrl = "uploads/aktivnosti/matematika.png", CategoryId = 2 },
                new Option { Id = 11, Name = "Informatika", ImageUrl = "uploads/aktivnosti/informatika.png", CategoryId = 2 },
                new Option { Id = 12, Name = "Programiranje", ImageUrl = "uploads/aktivnosti/programiranje.png", CategoryId = 2 },
                new Option { Id = 13, Name = "Ekonomija", ImageUrl = "uploads/aktivnosti/ekonomija.png", CategoryId = 2 },
                new Option { Id = 14, Name = "Medicina", ImageUrl = "uploads/aktivnosti/medicina.png", CategoryId = 2 },
                new Option { Id = 15, Name = "Hemija", ImageUrl = "uploads/aktivnosti/hemija.png", CategoryId = 2 },
                new Option { Id = 16, Name = "Pravo", ImageUrl = "uploads/aktivnosti/pravo.png", CategoryId = 2 },
                new Option { Id = 17, Name = "Umetnost", ImageUrl = "uploads/aktivnosti/umetnost.png", CategoryId = 2 },
                new Option { Id = 18, Name = "Geografija", ImageUrl = "uploads/aktivnosti/geografija.png", CategoryId = 2 },
                new Option { Id = 19, Name = "Fizika", ImageUrl = "uploads/aktivnosti/fizika.png", CategoryId = 2 },
                new Option { Id = 20, Name = "Jezici", ImageUrl = "uploads/aktivnosti/jezici.png", CategoryId = 2 },

                new Option { Id = 21, Name = "Mala grupa", ImageUrl = "uploads/aktivnosti/mala_grupa.png", CategoryId = 3 },
                new Option { Id = 22, Name = "Veća grupa", ImageUrl = "uploads/aktivnosti/veca_grupa.png", CategoryId = 3 },
                new Option { Id = 23, Name = "Online", ImageUrl = "uploads/aktivnosti/online.png", CategoryId = 3 },
                new Option { Id = 24, Name = "Uživo", ImageUrl = "uploads/aktivnosti/uzivo.png", CategoryId = 3 },
                new Option { Id = 25, Name = "1 na 1", ImageUrl = "uploads/aktivnosti/1_na_1.png", CategoryId = 3 },
                new Option { Id = 26, Name = "Tim", ImageUrl = "uploads/aktivnosti/tim.png", CategoryId = 3 },
                new Option { Id = 27, Name = "Hibridno", ImageUrl = "uploads/aktivnosti/hibridno.png", CategoryId = 3 },
                new Option { Id = 28, Name = "Radionica", ImageUrl = "uploads/aktivnosti/radionica.png", CategoryId = 3 }
            );
        }
    }
}
