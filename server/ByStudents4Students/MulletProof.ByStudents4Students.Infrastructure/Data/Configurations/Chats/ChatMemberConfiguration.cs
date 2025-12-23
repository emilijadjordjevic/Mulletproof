using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Chats
{
    public class ChatMemberConfiguration : IEntityTypeConfiguration<ChatMember>
    {
        public void Configure(EntityTypeBuilder<ChatMember> builder)
        {
            builder.ToTable("chat_members");

            builder.HasKey(m => new { m.ChatId, m.UserId });

            builder.Property(m => m.Role)
                .IsRequired()
                .HasConversion<string>()
                .HasMaxLength(20);

            builder.Property(m => m.JoinedAt)
                .IsRequired();

            builder.Property(m => m.LeftAt);

            builder.Property(m => m.LastReadAt);

            builder.HasIndex(m => m.UserId);
            builder.HasIndex(m => new { m.ChatId, m.LeftAt });
            builder.HasIndex(m => new { m.UserId, m.LeftAt });
        }
    }
}