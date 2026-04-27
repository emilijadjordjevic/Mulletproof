using Microsoft.AspNetCore.Http;
using MulletProof.ByStudents4Students.Application.Interfaces.Repositories;
using System.Security.Claims;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories
{
    public class UserContext : IUserContext
    {
        private readonly IHttpContextAccessor _http;

        public UserContext(IHttpContextAccessor http)
        {
            _http = http;
        }

        public Guid UserId
        {
            get
            {
                var user = _http.HttpContext?.User;

                if (user?.Identity?.IsAuthenticated != true)
                    throw new UnauthorizedAccessException("User is not authenticated (no HttpContext.User).");

                var idValue =
                    user.FindFirst(ClaimTypes.NameIdentifier)?.Value ??
                    user.FindFirst("sub")?.Value ??
                    user.FindFirst("userid")?.Value ??
                    user.FindFirst("userId")?.Value;

                if (string.IsNullOrWhiteSpace(idValue))
                    throw new UnauthorizedAccessException("JWT does not contain user id claim (NameIdentifier/sub).");

                if (!Guid.TryParse(idValue, out var id))
                    throw new UnauthorizedAccessException($"User id claim is not a GUID: '{idValue}'.");

                return id;
            }
        }

        public string? FullName =>
            _http.HttpContext?.User?.FindFirst(ClaimTypes.Name)?.Value;
    }
}