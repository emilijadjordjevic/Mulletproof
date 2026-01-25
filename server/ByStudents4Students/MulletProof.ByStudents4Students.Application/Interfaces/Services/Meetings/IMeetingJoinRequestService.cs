using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings
{
    public interface IMeetingJoinRequestService
    {
        Task<Guid> RequestJoinAsync(Guid meetingId, string? message, CancellationToken ct);
        Task ApproveAsync(Guid requestId, CancellationToken ct);
        Task DeclineAsync(Guid requestId, CancellationToken ct);
        Task<List<PendingJoinRequestDto>> GetPendingAsync(Guid meetingId, CancellationToken ct);
    }
}
