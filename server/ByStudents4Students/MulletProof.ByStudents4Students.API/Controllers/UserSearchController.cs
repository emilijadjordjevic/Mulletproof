using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/users/search")]
    public class UserSearchController : Controller
    {
        private readonly IUserSearchService _service;

        public UserSearchController(IUserSearchService service)
        {
            _service = service;
        }

        [HttpPost]
        public async Task<IActionResult> Search([FromQuery] Guid currentUserId, [FromBody] UserSearchRequestDto filters)
        {
            var result = await _service.SearchAsync(currentUserId, filters);
            return Ok(result);
        }
    }
}
