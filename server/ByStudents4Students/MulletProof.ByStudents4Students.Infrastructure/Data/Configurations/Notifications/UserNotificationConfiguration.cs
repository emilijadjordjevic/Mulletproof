using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Notifications;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Notifications
{
    public class UserNotificationConfiguration : IEntityTypeConfiguration<UserNotification>
    {
        public void Configure(EntityTypeBuilder<UserNotification> b)
        {
            b.ToTable("notifications");

            b.HasKey(x => x.Id);

            b.Property(x => x.UserId).IsRequired();

            b.Property(x => x.Type)
                .IsRequired();

            b.Property(x => x.Title)
                .IsRequired()
                .HasMaxLength(120);

            b.Property(x => x.Body)
                .IsRequired()
                .HasMaxLength(500);

            b.Property(x => x.IsRead)
                .IsRequired()
                .HasDefaultValue(false);

            b.Property(x => x.CreatedAt)
                .IsRequired();

            b.Property(x => x.MeetingId);
            b.Property(x => x.MeetingInviteId);
            b.Property(x => x.ChatId);
            b.Property(x => x.ChatMessageId);

            b.HasIndex(x => new { x.UserId, x.IsRead, x.CreatedAt });
            b.HasIndex(x => x.UserId);
        }
    }
}
