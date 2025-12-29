using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UserEventConfiguration : IEntityTypeConfiguration<UserEvent>
    {
        public void Configure(EntityTypeBuilder<UserEvent> builder)
        {
            builder.ToTable("user_events");

            builder.HasKey(ue => new { ue.UserId, ue.EventId });

            builder.HasOne(ue => ue.User)
                .WithMany()
                .HasForeignKey(ue => ue.UserId);

            builder.HasOne(ue => ue.Event)
                .WithMany()
                .HasForeignKey(ue => ue.EventId);
        }
    }
}
