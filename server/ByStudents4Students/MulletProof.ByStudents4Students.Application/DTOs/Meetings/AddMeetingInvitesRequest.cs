using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public sealed record AddMeetingInvitesRequest(List<Guid> InvitedUserIds);
}
