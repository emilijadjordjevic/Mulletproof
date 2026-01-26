using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Meetings
{
    public class MeetingConfiguration : IEntityTypeConfiguration<Meeting>
    {
        public void Configure(EntityTypeBuilder<Meeting> b)
        {
            b.ToTable("meetings");
            b.HasKey(x => x.Id);

            b.Property(x => x.Title).HasMaxLength(200).IsRequired();
            b.Property(x => x.Location).HasMaxLength(250).IsRequired();
            b.Property(x => x.Description).HasMaxLength(2000);
            b.Property(x => x.MaxParticipants);

            b.HasIndex(x => x.OrganizerId);
            b.HasIndex(x => x.StartsAt);

            b.HasOne(m => m.Organizer)
                 .WithMany()
                 .HasForeignKey(m => m.OrganizerId)
                 .OnDelete(DeleteBehavior.Restrict);


            b.HasOne(x => x.ActivityOption)
                 .WithMany()
                 .HasForeignKey(x => x.ActivityTypeOptionId)
                 .OnDelete(DeleteBehavior.Restrict);

            b.HasMany(x => x.Participants)
                .WithOne(p => p.Meeting)
                .HasForeignKey(p => p.MeetingId)
                .OnDelete(DeleteBehavior.Cascade);

            b.HasOne(x => x.Chat)
                .WithOne(c => c.Meeting)
                .HasForeignKey<Chat>(c => c.MeetingId)
                .OnDelete(DeleteBehavior.Cascade);

            b.HasMany(x => x.Invites)
                .WithOne(i => i.Meeting)
                .HasForeignKey(i => i.MeetingId)
                .OnDelete(DeleteBehavior.Cascade);

            b.Property(x => x.ImageUrl).HasMaxLength(500).IsRequired(false);
            b.HasData(
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000001"),
                    OrganizerId = Guid.Parse("cf7475d9-6dd2-4903-837a-5238233b933d"),
                    Title = "Math Study Group",
                    StartsAt = DateTimeOffset.Parse("2026-01-15 18:00:00+01"),
                    Location = "PMF Kragujevac - Room 101",
                    Description = "Algebra exercises",
                    IsPublic = true,
                    ActivityTypeOptionId = 5,
                    MaxParticipants = 20
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000002"),
                    OrganizerId = Guid.Parse("3f949699-b1e4-4b57-a3fa-ef9ff1c1ed2d"),
                    Title = "Programming Practice",
                    StartsAt = DateTimeOffset.Parse("2026-01-16 17:30:00+01"),
                    Location = "PMF Kragujevac - Lab 2",
                    Description = "C# algorithms",
                    IsPublic = true,
                    ActivityTypeOptionId = 12,
                    MaxParticipants = 25
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000003"),
                    OrganizerId = Guid.Parse("ae7eb9dc-a173-4389-8370-0c90c9c06053"),
                    Title = "Physics Homework Meetup",
                    StartsAt = DateTimeOffset.Parse("2026-01-17 16:00:00+01"),
                    Location = "Online - Discord",
                    Description = "Physics problems",
                    IsPublic = true,
                    ActivityTypeOptionId = 7,
                    MaxParticipants = 30
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000004"),
                    OrganizerId = Guid.Parse("1ec8965d-fbc3-4fc0-9a5b-51534861efd9"),
                    Title = "Exam Preparation Session",
                    StartsAt = DateTimeOffset.Parse("2026-01-18 12:00:00+01"),
                    Location = "Library Kragujevac",
                    Description = "Exam prep",
                    IsPublic = true,
                    ActivityTypeOptionId = 20,
                    MaxParticipants = 50
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000005"),
                    OrganizerId = Guid.Parse("81916c08-a954-4742-9b7b-71022716fcde"),
                    Title = "Algorithms Workshop",
                    StartsAt = DateTimeOffset.Parse("2026-01-19 19:00:00+01"),
                    Location = "ETF Belgrade - Room 12",
                    Description = "DS & Algo",
                    IsPublic = true,
                    ActivityTypeOptionId = 3,
                    MaxParticipants = 40
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000006"),
                    OrganizerId = Guid.Parse("ffa2c273-9452-473c-9f42-18ae796d1ff8"),
                    Title = "Database Study Night",
                    StartsAt = DateTimeOffset.Parse("2026-01-20 20:00:00+01"),
                    Location = "FTN Novi Sad - Room 3",
                    Description = "SQL & DB modeling",
                    IsPublic = true,
                    ActivityTypeOptionId = 15,
                    MaxParticipants = 35
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000007"),
                    OrganizerId = Guid.Parse("34e2492b-1008-4192-acd3-dcd371a6e295"),
                    Title = "Project Planning Meeting",
                    StartsAt = DateTimeOffset.Parse("2026-01-21 18:00:00+01"),
                    Location = "Online - Teams",
                    Description = "Semester project planning",
                    IsPublic = true,
                    ActivityTypeOptionId = 28,
                    MaxParticipants = 10
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000008"),
                    OrganizerId = Guid.Parse("94a307ed-2779-473b-981e-a69f612200cc"),
                    Title = "Study Group: Analysis",
                    StartsAt = DateTimeOffset.Parse("2026-01-22 17:00:00+01"),
                    Location = "PMF Novi Sad - Room 210",
                    Description = "Mathematical analysis",
                    IsPublic = true,
                    ActivityTypeOptionId = 1,
                    MaxParticipants = 20
                },
                new Meeting
                {
                    Id = Guid.Parse("11111111-0000-0000-0000-000000000009"),
                    OrganizerId = Guid.Parse("010c759a-de85-4902-981b-08612804e01c"),
                    Title = "Colloquium Prep",
                    StartsAt = DateTimeOffset.Parse("2026-01-23 16:30:00+01"),
                    Location = "Library",
                    Description = "Colloquium preparation",
                    IsPublic = true,
                    ActivityTypeOptionId = 9,
                    MaxParticipants = 15
                }
            );

        }
    }
}
