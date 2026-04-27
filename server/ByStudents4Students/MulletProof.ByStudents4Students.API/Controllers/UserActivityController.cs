using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Statistics;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/activity")]
    public class UserActivityController : Controller
    {
        private readonly IUserActivityService _userActivityService;

        public UserActivityController(IUserActivityService userActivityService)
        {
            _userActivityService = userActivityService;
        }

        [Authorize]
        [HttpGet("me/history")]
        public async Task<ActionResult<IReadOnlyList<UserActivityHistoryDto>>> GetMyHistory()
        {
            var userId = User.GetUserId();
            return Ok(await _userActivityService.GetHistoryAsync(userId));
        }

        [Authorize]
        [HttpGet("me/statistics")]
        public async Task<ActionResult<UserStatisticsDto>> GetMyStatistics()
        {
            var userId = User.GetUserId();
            return Ok(await _userActivityService.GetStatisticsAsync(userId));
        }

        [Authorize]
        [HttpPut("events/{eventId}/feedback")]
        public async Task<IActionResult> SetFeedback(Guid eventId, [FromBody] bool wasUseful)
        {
            var userId = User.GetUserId();
            await _userActivityService.SetFeedbackAsync(userId, eventId, wasUseful);
            return NoContent();
        }

    }
}
