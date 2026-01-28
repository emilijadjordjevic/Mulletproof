using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public record ChatMemberInfoDto(
       Guid UserId,
       string FullName,
       string? ProfileImageUrl,
       int Status,
       DateTimeOffset? StatusUpdatedAt,
       double? Latitude,
       double? Longitude,
       bool IsLocationVisible,
       DateTimeOffset? LocationUpdatedAt,
       DateTimeOffset? LastReadAt,
       int PresenceStatus,
       DateTimeOffset? PresenceUpdatedAt,
       DateTimeOffset? LastSeenAt
    );
}