using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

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
        public IActionResult Index()
        {
            return View();
        }
    }
}