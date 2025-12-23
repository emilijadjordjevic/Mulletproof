using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Event;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    internal class EventOptionConfiguration : IEntityTypeConfiguration<EventOption>
    {
        public void Configure(EntityTypeBuilder<EventOption> builder)
        {
            builder.ToTable("event_options");

            builder.HasKey(eo => new { eo.EventId, eo.OptionId });

            builder.HasOne(eo => eo.Event)
                .WithMany(e => e.EventOptions)
                .HasForeignKey(eo => eo.EventId);

            builder.HasOne(eo => eo.Option)
                .WithMany()
                .HasForeignKey(eo => eo.OptionId);
        }
    }
}
