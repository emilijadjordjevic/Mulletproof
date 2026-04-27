using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Meetings
{
    public record CalendarViewDto(
        DateTimeOffset StartDate,
        DateTimeOffset EndDate,
        List<CalendarMeetingDto> Meetings
    );
}
