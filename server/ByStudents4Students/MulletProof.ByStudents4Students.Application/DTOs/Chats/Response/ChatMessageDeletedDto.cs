using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Chats.Response
{
    public record ChatMessageDeletedDto(
        Guid ChatId,
        Guid MessageId,
        DateTimeOffset DeletedAt
    );
}