using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Meetings
{
    public class MeetingUserReviewConfiguration : IEntityTypeConfiguration<MeetingUserReview>
    {
        public void Configure(EntityTypeBuilder<MeetingUserReview> b)
        {
            b.ToTable("meeting_user_reviews");

            b.HasKey(x => x.Id);

            b.Property(x => x.Rating)
                .IsRequired();

            b.Property(x => x.Comment)
                .HasMaxLength(2000);

            b.Property(x => x.CreatedAt)
                .HasDefaultValueSql("NOW()");

            b.HasIndex(x => new
            {
                x.MeetingId,
                x.ReviewerUserId,
                x.ReviewedUserId
            })
            .IsUnique();

            b.HasOne(x => x.Meeting)
                .WithMany()
                .HasForeignKey(x => x.MeetingId)
                .OnDelete(DeleteBehavior.Cascade);

            b.HasOne(x => x.ReviewerUser)
                .WithMany()
                .HasForeignKey(x => x.ReviewerUserId)
                .OnDelete(DeleteBehavior.Restrict);

            b.HasOne(x => x.ReviewedUser)
                .WithMany()
                .HasForeignKey(x => x.ReviewedUserId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}
