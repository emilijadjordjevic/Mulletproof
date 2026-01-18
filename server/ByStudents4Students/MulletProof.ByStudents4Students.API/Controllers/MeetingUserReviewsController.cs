using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Meetings;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Meetings;
using MulletProof.ByStudents4Students.Common.Helpers;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Authorize]
    [Route("api/meetings/{meetingId:guid}/reviews")]
    public class MeetingUserReviewsController : ControllerBase
    {
        private readonly IMeetingUserReviewService _service;

        public MeetingUserReviewsController(IMeetingUserReviewService service)
        {
            _service = service;
        }

        [HttpPost]
        public async Task<IActionResult> CreateOrUpdate(Guid meetingId, [FromBody] CreateOrUpdateUserReviewRequest request, CancellationToken ct)
        {
            var reviewerUserId = User.GetUserId();

            await _service.CreateOrUpdateAsync(
                meetingId,
                reviewerUserId,
                request.ReviewedUserId,
                request.Rating,
                request.Comment,
                ct);

            return NoContent();
        }

        [HttpDelete("{reviewedUserId:guid}")]
        public async Task<IActionResult> Delete(Guid meetingId, Guid reviewedUserId, CancellationToken ct)
        {
            var reviewerUserId = User.GetUserId();

            await _service.DeleteAsync(
                meetingId,
                reviewerUserId,
                reviewedUserId,
                ct);

            return NoContent();
        }
    }
}
