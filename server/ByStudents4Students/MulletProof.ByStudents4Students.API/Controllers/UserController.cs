using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs;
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

        public UserController(IUserService userService)
        {
            _userService = userService;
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
    }
}