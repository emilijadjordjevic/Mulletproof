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

        [HttpGet("{facultyId:guid}/programs")]
        public async Task<ActionResult<List<StudyProgramDto>>> GetStudyPrograms(Guid facultyId)
        {
            if (facultyId == Guid.Empty)
                return BadRequest("Invalid faculty id.");

            var programs = await _service.GetStudyProgramsForFacultyAsync(facultyId);
            return Ok(programs);
        }

        [HttpGet("programs/{studyProgramId:guid}/years")]
        public async Task<ActionResult<List<StudyYearDto>>> GetStudyYears(Guid studyProgramId)
        {
            if (studyProgramId == Guid.Empty)
                return BadRequest("Invalid study program id.");

            var years = await _service.GetStudyYearsForProgramAsync(studyProgramId);
            return Ok(years);
        }
    }
} 