using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.University;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/faculty")]
    public class FacultyController : Controller
    {
        IFacultyUniversityService _service;

        public FacultyController(IFacultyUniversityService service) 
        {
            _service = service;
        }


        [HttpGet("by-email")]
        public async Task<ActionResult<UniversityFacultyDto>> GetUniversityAndFaculty([FromQuery] string email)
        {
            if (string.IsNullOrWhiteSpace(email))
                return BadRequest("Email is required.");

            var result = await _service.GetUniversityAndFaculty(email);
            return Ok(result);
        }
    }
}