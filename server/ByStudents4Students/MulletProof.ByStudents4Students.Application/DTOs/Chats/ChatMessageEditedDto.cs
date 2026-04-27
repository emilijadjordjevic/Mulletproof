using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Chats
{
    public record ChatMessageEditedDto(Guid ChatId, Guid MessageId, string Content, DateTimeOffset EditedAt);
}
