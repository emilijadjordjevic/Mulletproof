using System.IdentityModel.Tokens.Jwt;
using System.Security.Claims;

namespace MulletProof.ByStudents4Students.Common.Helpers  
{
    public static class ClaimsPrincipalExtensions 
    {
        public static string GetEmail(this ClaimsPrincipal user)
        {
            var email = user.FindFirst(ClaimTypes.Email)?.Value
                        ?? user.FindFirst("email")?.Value
                        ?? user.FindFirst(JwtRegisteredClaimNames.Email)?.Value;

            if (string.IsNullOrEmpty(email))
                throw new UnauthorizedAccessException("Email claim is missing from token.");

            return email;
        }

        public static Guid GetUserId(this ClaimsPrincipal user)
        {
            var idClaim = user.FindFirst(ClaimTypes.NameIdentifier)?.Value
                          ?? user.FindFirst("sub")?.Value;

            if (!Guid.TryParse(idClaim, out var id))
                throw new UnauthorizedAccessException("User ID claim is missing or invalid.");

            return id;
        }
    }
}