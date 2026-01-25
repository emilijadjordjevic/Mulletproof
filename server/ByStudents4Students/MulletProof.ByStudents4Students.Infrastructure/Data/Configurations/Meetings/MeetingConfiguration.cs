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
        }
    }
}
