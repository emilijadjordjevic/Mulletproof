using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using MulletProof.ByStudents4Students.Domain.Entities.Users;
using System.Reflection.Emit;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Meetings
{
    public class MeetingParticipantConfiguration : IEntityTypeConfiguration<MeetingParticipant>
    {
        public void Configure(EntityTypeBuilder<MeetingParticipant> builder)
        {
            builder.ToTable("meeting_participants");
            builder.HasKey(x => new { x.MeetingId, x.UserId });

            builder.HasOne(x => x.Meeting)
                  .WithMany(m => m.Participants)
                  .HasForeignKey(x => x.MeetingId)
                  .OnDelete(DeleteBehavior.Cascade);

            builder.HasOne<User>()  
                  .WithMany()
                  .HasForeignKey(x => x.UserId)
                  .OnDelete(DeleteBehavior.Restrict);

            builder.Property(x => x.JoinedAt)
                  .IsRequired()
                  .HasDefaultValueSql("now()");

            builder.HasOne(x => x.User)
                .WithMany() 
                .HasForeignKey(x => x.UserId)
                .OnDelete(DeleteBehavior.Restrict);

            builder.HasIndex(x => x.UserId);
        }
    }
}
