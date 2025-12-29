using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.User;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class UserRelationshipConfiguration : IEntityTypeConfiguration<UserRelationship>
    {
        public void Configure(EntityTypeBuilder<UserRelationship> builder)
        {
            builder.ToTable("user_relationships");

            builder.HasOne(ur => ur.SourceUser)
                .WithMany(u => u.RelationshipsInitiated)
                .HasForeignKey(ur => ur.SourceUserId)
                .OnDelete(DeleteBehavior.Restrict);

            builder.HasOne(ur => ur.TargetUser)
                .WithMany(u => u.RelationshipsReceived)
                .HasForeignKey(ur => ur.TargetUserId)
                .OnDelete(DeleteBehavior.Restrict);
        }
    }
}
