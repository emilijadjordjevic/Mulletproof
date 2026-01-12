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
        public Guid UserId =>
        Guid.Parse(
            _http.HttpContext!
                .User
                .FindFirst(ClaimTypes.NameIdentifier)!
                .Value
        );

        public string? FullName =>
        _http.HttpContext?.User?.FindFirst(ClaimTypes.Name)?.Value;
    }
}