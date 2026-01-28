using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public sealed class PresenceChangedDto
    {
        public Guid ChatId { get; init; }
        public Guid UserId { get; init; }
        public bool IsOnline { get; init; }
        public DateTimeOffset PresenceUpdatedAt { get; init; }
        public DateTimeOffset? LastSeenAt { get; init; }
    }
}