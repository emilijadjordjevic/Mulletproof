using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class UserStatusDto
    {
        public UserStatus Status { get; set; }
        public DateTime? UpdatedAt { get; set; }
    }

}
