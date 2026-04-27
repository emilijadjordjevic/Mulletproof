using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class ChangeUserStatusRequest
    {
        public UserStatus Status { get; set; }
    }
}
