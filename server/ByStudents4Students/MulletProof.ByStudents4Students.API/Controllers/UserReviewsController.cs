using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/users/{userId:guid}/reviews")]
    public class UserReviewsController : ControllerBase
    {
        private readonly IMeetingUserReviewService _service;

        public UserReviewsController(IMeetingUserReviewService service)
        {
            _service = service;
        }

        [HttpGet]
        public async Task<IActionResult> Get(Guid userId, CancellationToken ct)
        {
            return Ok(await _service.GetUserReviewsAsync(userId, ct));
        }
    }
}
