using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Common.Helpers;
using MulletProof.ByStudents4Students.Domain.Entities.User;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/users")]
    public class UserController : Controller
    {
        private readonly IUserService _userService;
        private readonly IStudySelectionService _studySelection;
        private readonly IUserRecommendationService _userRecommendationService;

        public UserController(IUserService userService, IStudySelectionService studySelectionService, IUserRecommendationService userRecommendationService)
        {
            _userService = userService;
            _studySelection = studySelectionService;
            _userRecommendationService = userRecommendationService;
        }

        [HttpPatch("{id}/gender")]
        public async Task<IActionResult> UpdateGender(Guid id, [FromBody] UpdateGenderDto dto)
        {
            await _userService.UpdateGender(id, dto);
            return Ok(new { message = "Gender updated successfully" });
        }

        [HttpPost("upload-picture")]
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

        [HttpPost("study-program")]
        public async Task<IActionResult> SelectStudyProgram([FromBody] SelectStudyProgramDto dto)
        {
            if (dto.StudyProgramId == Guid.Empty)
                return BadRequest("StudyProgramId is required.");

            var userId = User.GetUserId();
            await _studySelection.SelectStudyProgramAsync(userId, dto.StudyProgramId);

            return Ok(new { message = "Study program selected successfully." });
        }

        [HttpPost("study-year")]
        public async Task<IActionResult> SelectStudyYear([FromBody] SelectStudyYearDto dto)
        {
            if (dto.StudyYearId == Guid.Empty)
                return BadRequest("StudyYearId is required.");

            var userId = User.GetUserId();
            await _studySelection.SelectStudyYearAsync(userId, dto.StudyYearId);

            return Ok(new { message = "Study year selected successfully." });
        }

        [HttpGet("{userId}/recommendations")]
        public async Task<IActionResult> GetUserRecommendations(Guid userId)
        {
            var result = await _userRecommendationService.RecommendUsersAsync(userId);
            return Ok(result);
        }
    }
}