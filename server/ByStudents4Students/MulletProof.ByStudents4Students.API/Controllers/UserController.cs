using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;
using MulletProof.ByStudents4Students.Application.Services;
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

        public UserController(IUserService userService, IStudySelectionService studySelectionService)
        {
            _userService = userService;
            _studySelection = studySelectionService;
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
    }
}