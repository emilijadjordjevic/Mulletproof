using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Chats;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Chats
{
    public class ChatConfiguration : IEntityTypeConfiguration<Chat>
    {
        public void Configure(EntityTypeBuilder<Chat> builder)
        {
            builder.ToTable("chats");

            builder.HasKey(c => c.Id);

            builder.Property(c => c.Type)
                .IsRequired()
                .HasConversion<string>()
                .HasMaxLength(20);

            builder.Property(c => c.Title)
                .HasMaxLength(120);

            builder.Property(c => c.CreatedAt)
                .IsRequired();

            builder.Property(c => c.MeetingId)
                .IsRequired();

            builder.HasIndex(c => c.MeetingId).IsUnique();

            builder.HasMany(c => c.Members)
                .WithOne(m => m.Chat)
                .HasForeignKey(m => m.ChatId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.HasMany(c => c.Messages)
                .WithOne(m => m.Chat)
                .HasForeignKey(m => m.ChatId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.HasMany(c => c.Invites)
                .WithOne(i => i.Chat)
                .HasForeignKey(i => i.ChatId)
                .OnDelete(DeleteBehavior.Cascade);

            builder.HasIndex(c => c.CreatedAt);
            builder.HasIndex(c => c.Type);
        }
    }
}