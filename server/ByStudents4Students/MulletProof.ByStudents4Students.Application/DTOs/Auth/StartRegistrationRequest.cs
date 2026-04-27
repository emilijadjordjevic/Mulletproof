using System.ComponentModel.DataAnnotations;

namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class StartRegistrationRequest
    {
        [Required, EmailAddress]
        [RegularExpression(@"^[^@\s]+@pmf\.kg\.ac\.rs$")]
        public string Email { get; set; } = null!;
    }
}
