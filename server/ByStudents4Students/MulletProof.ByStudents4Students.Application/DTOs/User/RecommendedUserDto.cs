using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.DTOs.User
{
    public class RecommendedUserDto
    {
        public Guid UserId { get; set; }
        public string? Username { get; set; }
        public string? ProfileImageUrl { get; set; }
        public int Score { get; set; }
    }
}
