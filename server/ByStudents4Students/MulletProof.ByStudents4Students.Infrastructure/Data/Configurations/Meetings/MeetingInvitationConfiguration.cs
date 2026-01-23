using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Meetings
{
    public class MeetingInvitationConfiguration : IEntityTypeConfiguration<MeetingInvitation>
    {
        public void Configure(EntityTypeBuilder<MeetingInvitation> builder)
        {
            builder.ToTable("meeting_invitations");

            builder.HasKey(x => x.Id);

            builder.Property(x => x.Status).IsRequired();
            builder.Property(x => x.CreatedAt).IsRequired();

            builder.Property(x => x.RespondedAt).IsRequired(false);

            builder.HasIndex(x => new { x.MeetingId, x.InvitedUserId }).IsUnique();

            builder.HasOne(x => x.Meeting)
                .WithMany() 
                .HasForeignKey(x => x.MeetingId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.HasOne(x => x.InvitedUser)
                .WithMany() 
                .HasForeignKey(x => x.InvitedUserId)
                .OnDelete(DeleteBehavior.Restrict);

            builder.HasOne(x => x.InvitedByUser)
                .WithMany()
                .HasForeignKey(x => x.InvitedByUserId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}
