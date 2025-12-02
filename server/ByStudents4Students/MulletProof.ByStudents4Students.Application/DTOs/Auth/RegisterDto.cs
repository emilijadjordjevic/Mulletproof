using Microsoft.AspNetCore.Http;
using System.ComponentModel.DataAnnotations;

namespace MulletProof.ByStudents4Students.Application.DTOs.Auth
{
    public class RegisterDto
    {
        [Required, StringLength(50)]
        public string FirstName { get; set; } = string.Empty;

        [Required, StringLength(50)]
        public string LastName { get; set; } = string.Empty;

        [Required, EmailAddress]
        [RegularExpression(@"^[^@\s]+@pmf\.kg\.ac\.rs$")]
        public string Email { get; set; } = string.Empty;

        [Required]
        public string Username { get; set; } = string.Empty;

        [Required]
        public string Password { get; set; } = string.Empty;

        public IFormFile? ProfileImage { get; set; }
    }
}