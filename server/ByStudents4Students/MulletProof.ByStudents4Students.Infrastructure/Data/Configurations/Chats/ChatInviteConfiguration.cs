using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Chats
{
    public class ChatInviteConfiguration : IEntityTypeConfiguration<ChatInvite>
    {
        public void Configure(EntityTypeBuilder<ChatInvite> builder)
        {
            builder.ToTable("chat_invites");

            builder.HasKey(i => i.Id);

            builder.Property(i => i.ChatId)
                .IsRequired();

            builder.Property(i => i.InvitedUserId)
                .IsRequired();

            builder.Property(i => i.InvitedByUserId)
                .IsRequired();

            builder.Property(i => i.Status)
                .IsRequired()
                .HasConversion<string>()
                .HasMaxLength(20);

            builder.Property(i => i.CreatedAt)
                .IsRequired();

            builder.Property(i => i.RespondedAt);

            builder.HasIndex(i => i.ChatId);
            builder.HasIndex(i => new { i.InvitedUserId, i.Status });
            builder.HasIndex(i => i.CreatedAt);

            builder.HasIndex(i => new { i.ChatId, i.InvitedUserId, i.Status })
                .IsUnique();
        }
    }
}