using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record MeetingInviteDto
    (
        Guid Id,
        Guid MeetingId,
        Guid InvitedUserId,
        Guid InvitedByUserId,
        int Status,
        DateTimeOffset CreatedAt,
        DateTimeOffset? RespondedAt,
        string? Message
    );
}
