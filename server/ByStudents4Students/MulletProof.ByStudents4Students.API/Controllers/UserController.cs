using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.Category;
using MulletProof.ByStudents4Students.Application.DTOs.Location;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Services;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities.Users;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/users")]
    public class UserController : Controller
    {
        private readonly IUserService _userService;
        private readonly IStudySelectionService _studySelection;
        private readonly IUserRecommendationService _userRecommendationService;
        private readonly IUserReportService _userReportService;
        private readonly IUserLocationService _location;

        public UserController(IUserService userService, IStudySelectionService studySelectionService, IUserRecommendationService userRecommendationService, IUserReportService userReportService, IUserLocationService location)
        {
            _userService = userService;
            _studySelection = studySelectionService;
            _userRecommendationService = userRecommendationService;
            _userReportService = userReportService;
            _location = location;
        }

        [Authorize]
        [HttpGet("me")]
        public async Task<ActionResult<UserProfileDto>> GetMe()
        {
            var userId = User.GetUserId();
            var dto = await _userService.GetUserProfileAsync(userId);
            return Ok(dto);
        }

        [Authorize]
        [HttpPatch("me/profile")]
        public async Task<IActionResult> UpdateMyProfile([FromBody] UpdateUserProfileDto dto)
        {
            var userId = User.GetUserId();
            await _userService.UpdateUserProfileAsync(userId, dto);
            return Ok(new { message = "Profile updated successfully" });
        }

        [Authorize]
        [HttpPost("me/change-password")]
        public async Task<IActionResult> ChangeMyPassword([FromBody] ChangePasswordDto dto)
        {
            var userId = User.GetUserId();
            await _userService.ChangePasswordAsync(userId, dto);
            return Ok(new { message = "Password changed successfully." });
        }

        [HttpPatch("{id:guid}/profile")]
        public async Task<IActionResult> UpdateProfile(Guid id, [FromBody] UpdateUserProfileDto dto)
        {
            await _userService.UpdateUserProfileAsync(id, dto);
            return Ok(new { message = "Profile updated successfully" });
        }

        [HttpGet("{id:guid}")]
        public async Task<ActionResult<UserProfileDto>> GetById(Guid id)
        {
            var dto = await _userService.GetUserProfileAsync(id);
            return Ok(dto);
        }

        [HttpGet("exclude/{id:guid}")]
        public async Task<ActionResult<IEnumerable<UserProfileDto>>> GetAllExcept(Guid id)
        {
            var users = await _userService.GetAllExceptAsync(id);
            return Ok(users);
        }

        [HttpGet("filter")]
        public async Task<ActionResult<IEnumerable<UserProfileDto>>> GetUsersFiltered(
        [FromQuery] Guid excludedUserId,
        [FromQuery] string? city = null,
        [FromQuery] Guid? universityId = null)
        {
            var users = await _userService.GetFilteredUsersAsync(excludedUserId, city, universityId);
            return Ok(users);
        }


        [HttpPatch("{id}/gender")]
        public async Task<IActionResult> UpdateGender(Guid id, [FromBody] UpdateGenderDto dto)
        {
            await _userService.UpdateGender(id, dto);
            return Ok(new { message = "Gender updated successfully" });
        }

        [HttpPost("{userId}/upload-picture")]
        public async Task<IActionResult> UploadPicture(Guid userId, IFormFile image)
        {
            if (image == null || image.Length == 0)
                return BadRequest("No image uploaded.");

            var url = await _userService.UploadAvatarAsync(userId, image);
            return Ok(new { imageUrl = url, message = "Picture uploaded! Waiting for approval." });
        }

        [Authorize]
        [HttpPost("me/upload-picture")]
        public async Task<IActionResult> UploadPicture(IFormFile image)
        {
            if (image == null || image.Length == 0)
                return BadRequest("No image uploaded.");

            var userId = User.GetUserId();

            var url = await _userService.UploadAvatarAsync(userId, image);
            return Ok(new { imageUrl = url, message = "Picture uploaded! Waiting for approval." });
        }

        [HttpGet("{id}/options")]
        public async Task<IActionResult> GetUserOptions(Guid id)
        {
            var options = await _userService.GetUserOptionsAsync(id);

            return Ok(options);
        }

        [HttpPost("{id}/options/add")]
        public async Task<IActionResult> AddUserOption([FromBody] UserOption userOption)
        {
            await _userService.AddUserOptionAsync(userOption);

            return Ok(new { message = "User option added successfully." });
        }

        [HttpPost("{id}/options/remove")]
        public async Task<IActionResult> RemoveUserOption([FromBody] UserOption userOption)
        {
            await _userService.RemoveUserOption(userOption);

            return Ok(new { message = "User option removed successfully." });
        }

        [HttpPost("{userId}/study-program")]
        public async Task<IActionResult> SelectStudyProgram(Guid userId, [FromBody] SelectStudyProgramDto dto)
        {
            if (dto.StudyProgramId == Guid.Empty)
                return BadRequest("StudyProgramId is required.");

            await _studySelection.SelectStudyProgramAsync(userId, dto.StudyProgramId);

            return Ok(new { message = "Study program selected successfully." });
        }

        [HttpPost("{userId}/study-year")]
        public async Task<IActionResult> SelectStudyYear(Guid userId, [FromBody] SelectStudyYearDto dto)
        {
            if (dto.StudyYearId == Guid.Empty)
                return BadRequest("StudyYearId is required.");

            await _studySelection.SelectStudyYearAsync(userId, dto.StudyYearId);

            return Ok(new { message = "Study year selected successfully." });
        }

        [HttpGet("{userId}/recommendations")]
        public async Task<IActionResult> GetUserRecommendations(Guid userId)
        {
            var result = await _userRecommendationService.RecommendUsersAsync(userId);
            return Ok(result);
        }

        [Authorize]
        [HttpGet("me/recommendations")]
        public async Task<IActionResult> GetMyRecommendations(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var result = await _userRecommendationService.RecommendUsersAsync(userId);
            return Ok(result);
        }


        [Authorize]
        [HttpGet("me/options")]
        public async Task<IActionResult> GetMyOptions()
        {
            var userId = User.GetUserId();
            var optionIds = await _userService.GetUserOptionIdsAsync(userId);
            return Ok(optionIds);
        }

        [Authorize]
        [HttpPut("me/options")]
        public async Task<IActionResult> ReplaceMyOptions([FromBody] UpdateUserOptionsDto dto)
        {
            var userId = User.GetUserId();
            await _userService.ReplaceUserOptionsAsync(userId, dto.OptionIds);
            return Ok(new { message = "Preferences updated." });
        }

        [Authorize]
        [HttpDelete("me")]
        public async Task<IActionResult> DeleteMe(CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _userService.DeleteUserAsync(userId, ct);
            return Ok(new { message = "Account deleted." });
        }

        [HttpDelete("{id:guid}")]
        public async Task<IActionResult> DeleteUser(Guid id, CancellationToken ct)
        {
            await _userService.DeleteUserAsync(id, ct);
            return Ok(new { message = "User deleted." });
        }

        [HttpPost("search-query")]
        [Authorize]
        public async Task<ActionResult<List<UserProfileDto>>> SearchUsersByQuery([FromBody] UserQuerySearchRequest req, CancellationToken ct)
        {
            if (req == null || string.IsNullOrWhiteSpace(req.Query))
                return Ok(new List<UserProfileDto>());

            var currentUserId = User.GetUserId();

            var users = await _userService.SearchUsersByQueryAsync(currentUserId, req, ct);
            return Ok(users);
        }

        [HttpGet("{userId}/status")]
        public async Task<ActionResult<UserStatusDto>> GetStatus(Guid userId)
        {
            return Ok(await _userService.GetStatusAsync(userId));
        }

        [Authorize]
        [HttpPut("me/status")]
        public async Task<IActionResult> ChangeStatus(ChangeUserStatusRequest request)
        {
            var userId = User.GetUserId();
            await _userService.ChangeStatusAsync(userId, request.Status);
            return NoContent();
        }

        [Authorize]
        [HttpPost("{userId}/report")]
        public async Task<IActionResult> ReportUser(Guid userId, [FromBody] ReportUserRequestDto request)
        {
            var reporterId = User.GetUserId();

            await _userReportService.ReportUserAsync(
                reporterId,
                userId,
                request.Reason,
                request.Description);

            return Ok();
        }

        [HttpGet("{userId:guid}/meetings")]
        public async Task<IActionResult> GetUserMeetingCount(Guid userId, CancellationToken ct)
        {
            var count = await _userService.GetMeetingCountAsync(userId, ct);
            return Ok(new { count });
        }

        [Authorize]
        [HttpPut("me/location")]
        public async Task<IActionResult> UpdateMyLocation([FromBody] UpdateMyLocationRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _location.UpdateMyLocationAsync(userId, req, ct);
            return NoContent();
        }

        [Authorize]
        [HttpDelete("me/location")]
        public async Task<IActionResult> ClearMyLocation(CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _location.ClearMyLocationAsync(userId, ct);
            return NoContent();
        }

        [Authorize]
        [HttpGet("nearby")]
        public async Task<ActionResult<List<NearbyUserDto>>> Nearby(
            [FromQuery] double radiusMeters = 3000,
            [FromQuery] int limit = 50,
            CancellationToken ct = default)
        {
            var userId = User.GetUserId();
            var items = await _location.GetNearbyAsync(userId, radiusMeters, limit, ct);
            return Ok(items);
        }

        [Authorize]
        [HttpGet("me/location")]
        public async Task<ActionResult<MyLocationDto>> GetMyLocation(CancellationToken ct)
        {
            var userId = User.GetUserId();
            var dto = await _location.GetMyLocationAsync(userId, ct);
            return Ok(dto);
        }

        [Authorize]
        [HttpPut("me/presence")]
        public async Task<IActionResult> SetMyPresence([FromBody] SetPresenceRequest req, CancellationToken ct)
        {
            var userId = User.GetUserId();
            await _userService.SetPresenceAsync(userId, req.IsOnline, ct);
            return NoContent();
        }
    }
}