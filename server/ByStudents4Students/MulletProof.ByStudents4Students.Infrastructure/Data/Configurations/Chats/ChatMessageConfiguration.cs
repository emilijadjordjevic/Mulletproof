using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.ChangeTracking;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Chats
{
    public class ChatMessageConfiguration : IEntityTypeConfiguration<ChatMessage>
    {
        public void Configure(EntityTypeBuilder<ChatMessage> builder)
        {
            builder.ToTable("chat_messages");

            builder.HasKey(m => m.Id);

            builder.Property(m => m.ChatId)
                .IsRequired();

            builder.Property(m => m.SenderUserId)
                .IsRequired();

            builder.Property(m => m.Content)
                .IsRequired()
                .HasMaxLength(4000);

            builder.Property(m => m.CreatedAt)
                .IsRequired();

            builder.Property(m => m.EditedAt);
            builder.Property(m => m.DeletedAt);

            builder.HasIndex(m => new { m.ChatId, m.CreatedAt });
            builder.HasIndex(m => m.SenderUserId);
            builder.HasIndex(m => m.DeletedAt);

            builder.HasOne(x => x.SenderUser)
                .WithMany()
                .HasForeignKey(x => x.SenderUserId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}