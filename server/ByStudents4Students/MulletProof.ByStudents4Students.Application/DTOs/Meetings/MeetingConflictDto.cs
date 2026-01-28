using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record MeetingConflictDto(
       Guid MeetingId,
       string Title,
       DateTimeOffset StartsAt,
       string Location
   );
}
