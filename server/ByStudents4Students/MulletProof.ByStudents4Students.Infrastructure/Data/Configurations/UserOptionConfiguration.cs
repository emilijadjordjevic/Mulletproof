using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UserOptionConfiguration : IEntityTypeConfiguration<UserOption>
    {
        public void Configure(EntityTypeBuilder<UserOption> builder)
        {
            builder.ToTable("user_options");

            builder.HasKey(uo => new { uo.UserId, uo.OptionId });

            builder.HasOne(uo => uo.User)
                      .WithMany(u => u.UserOptions)
                      .HasForeignKey(uo => uo.UserId)
                      .OnDelete(DeleteBehavior.Cascade);

            builder.HasOne(uo => uo.Option)
                      .WithMany(o => o.UserOptions)
                      .HasForeignKey(uo => uo.OptionId)
                      .OnDelete(DeleteBehavior.Cascade);
        }
    }
}