using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.Chats
{
    public record ChatReadReceiptDto(
        Guid ChatId,
        Guid UserId,
        DateTimeOffset ReadAt
    );
}
