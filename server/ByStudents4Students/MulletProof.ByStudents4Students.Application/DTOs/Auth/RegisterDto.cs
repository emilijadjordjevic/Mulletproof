using Microsoft.AspNetCore.Http;
using System.ComponentModel.DataAnnotations;

namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class RegisterDto
    {
        [Required, EmailAddress]
        [RegularExpression(@"^[^@\s]+@pmf\.kg\.ac\.rs$")]
        public string Email { get; set; } = string.Empty;

        [Required]
        public string Password { get; set; } = string.Empty;
    }
}