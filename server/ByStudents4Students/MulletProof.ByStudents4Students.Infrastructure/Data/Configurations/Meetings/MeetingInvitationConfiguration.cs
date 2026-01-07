using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Meetings;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations.Meetings
{
    public class MeetingInvitationConfiguration : IEntityTypeConfiguration<MeetingInvitation>
    {
        public void Configure(EntityTypeBuilder<MeetingInvitation> builder)
        {
            builder.ToTable("meeting_invitations");

            builder.HasKey(x => x.Id);

            builder.Property(x => x.Status).IsRequired();
            builder.Property(x => x.CreatedAt).IsRequired();

            builder.HasIndex(x => new { x.MeetingId, x.InvitedUserId }).IsUnique();
        }
    }
}
