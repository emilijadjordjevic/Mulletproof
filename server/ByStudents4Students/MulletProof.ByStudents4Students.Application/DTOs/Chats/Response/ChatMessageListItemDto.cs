using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public record ChatMessageListItemDto(
        Guid Id,
        Guid ChatId,
        Guid UserId,
        string UserName,
        string? UserProfileImageUrl,
        string Content,
        DateTimeOffset CreatedAt
    );
}
