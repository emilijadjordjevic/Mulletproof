using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Event;


namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    
    public class EventConfiguration : IEntityTypeConfiguration<Event>
    {
        private static DateTime Utc(string s)
        {
            return DateTime.SpecifyKind(
                DateTime.Parse(s),
                DateTimeKind.Utc
            );
        }
        public void Configure(EntityTypeBuilder<Event> builder)
        {
            builder.ToTable("events");

            builder.HasKey(e => e.Id);

            builder.Property(e => e.Title)
                .IsRequired()
                .HasMaxLength(200);

            builder.Property(e => e.Description)
                .HasMaxLength(2000);

            builder.Property(e => e.StartTime)
                .IsRequired();

            builder.Property(e => e.CreatedAt)
                .IsRequired();

            builder.Property(e => e.Location)
                .HasMaxLength(300);

            builder.Property(e => e.ImageUrl)
                .HasMaxLength(500);

            builder.HasOne(e => e.CreatedByUser)
                .WithMany()
                .HasForeignKey(e => e.CreatedByUserId)
                .OnDelete(DeleteBehavior.Restrict);

            builder.HasMany(e => e.EventOptions)
                .WithOne(eo => eo.Event)
                .HasForeignKey(eo => eo.EventId);

            builder.HasMany(e => e.UserEvents)
                .WithOne(ue => ue.Event)
                .HasForeignKey(ue => ue.EventId);

            builder.HasData(
                new Event
                {
                    Id = Guid.Parse("aaaaaaaa-0000-0000-0000-000000000001"),
                    Title = "Java Study Group",
                    Description = "Zajedničko učenje za ispit iz OOP-a",
                    StartTime = Utc("2026-02-01 18:00:00"),
                    EndTime = Utc("2026-02-01 20:00:00"),
                    Location = "PMF Kragujevac - učionica 101",
                    ImageUrl = null,
                    CreatedByUserId = Guid.Parse("cf7475d9-6dd2-4903-837a-5238233b933d"),
                    CreatedAt = Utc("2026-01-20 12:00:00"),
                    IsCanceled = false
                },
                new Event
                {
                    Id = Guid.Parse("aaaaaaaa-0000-0000-0000-000000000002"),
                    Title = "Matematika 1 – pripreme",
                    Description = "Pripreme za kolokvijum iz matematike",
                    StartTime = Utc("2026-02-03 17:00:00"),
                    EndTime = Utc("2026-02-03 19:00:00"),
                    Location = "PMF Kragujevac - amfiteatar A",
                    ImageUrl = "/uploads/28518acd-7791-4804-afc3-60f0e1e1d96d.jpeg",
                    CreatedByUserId = Guid.Parse("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"),
                    CreatedAt = Utc("2026-01-20 12:00:00"),
                    IsCanceled = false
                },
                new Event
                {
                    Id = Guid.Parse("aaaaaaaa-0000-0000-0000-000000000003"),
                    Title = "Hackathon Weekend",
                    Description = "24h studentski hackathon",
                    StartTime = Utc("2026-02-10 10:00:00"),
                    EndTime = Utc("2026-02-11 10:00:00"),
                    Location = "Studentski centar Kragujevac",
                    ImageUrl = "https://example.com/hackathon.png",
                    CreatedByUserId = Guid.Parse("ae7eb9dc-a173-4389-8370-0c90c9c06053"),
                    CreatedAt = Utc("2026-01-20 12:00:00"),
                    IsCanceled = false
                },
                new Event
                {
                    Id = Guid.Parse("aaaaaaaa-0000-0000-0000-000000000004"),
                    Title = "SQL Workshop",
                    Description = "Radionica o PostgreSQL i SQL osnovama",
                    StartTime = Utc("2026-02-05 16:00:00"),
                    EndTime = Utc("2026-02-05 18:00:00"),
                    Location = "Online (Zoom)",
                    ImageUrl = null,
                    CreatedByUserId = Guid.Parse("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"),
                    CreatedAt = Utc("2026-01-20 12:00:00"),
                    IsCanceled = false
                },
                new Event
                {
                    Id = Guid.Parse("aaaaaaaa-0000-0000-0000-000000000005"),
                    Title = "Game Dev Meetup",
                    Description = "Druženje i diskusija o Unity game dev-u",
                    StartTime = Utc("2026-02-15 19:00:00"),
                    EndTime = Utc("2026-02-15 21:00:00"),
                    Location = "IT Hub Kragujevac",
                    ImageUrl = null,
                    CreatedByUserId = Guid.Parse("ffa2c273-9452-473c-9f42-18ae796d1ff8"),
                    CreatedAt = Utc("2026-01-20 12:00:00"),
                    IsCanceled = false
                }
            );

        }

    }
}