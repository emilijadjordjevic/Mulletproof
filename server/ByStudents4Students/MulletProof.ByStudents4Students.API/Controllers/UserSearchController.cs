using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.User;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/users/search")]
    public class UserSearchController : Controller
    {
        private readonly IUserSearchService _searchService;
        private readonly IFacultyUniversityService _academicService;
        private readonly ICategoryService _categoryService;

        public UserSearchController(
            IUserSearchService searchService,
            IFacultyUniversityService academicService,
            ICategoryService categoryService)
        {
            _searchService = searchService;
            _academicService = academicService;
            _categoryService = categoryService;
        }

        [HttpPost]
        public async Task<IActionResult> Search([FromQuery] Guid currentUserId, [FromBody] UserSearchRequestDto filters)
        {
            var result = await _searchService.SearchAsync(currentUserId, filters);
            return Ok(result);
        }

        [HttpGet("universities")]
        public async Task<IActionResult> GetUniversities()
        => Ok(await _academicService.GetAllUniversitiesAsync());

        [HttpGet("universities/{universityId:guid}/faculties")]
        public async Task<IActionResult> GetFaculties(Guid universityId)
            => Ok(await _academicService.GetFacultiesByUniversityIdAsync(universityId));

        [HttpGet("faculties/{facultyId:guid}/programs")]
        public async Task<IActionResult> GetPrograms(Guid facultyId)
            => Ok(await _academicService.GetStudyProgramsForFacultyAsync(facultyId));

        [HttpGet("programs/{programId:guid}/years")]
        public async Task<IActionResult> GetYears(Guid programId)
            => Ok(await _academicService.GetStudyYearsForProgramAsync(programId));

        [HttpGet("activities")]
        public async Task<IActionResult> GetActivities()
        {
            var options = await _categoryService.GetOptionsByCategoryIdAsync(1);
            return Ok(options); 
        }

        [HttpGet("faculties")]
        public async Task<IActionResult> GetAllFaculties()
        { 
            var faculties = await _academicService.GetAllFacultiesAsync();
            return Ok(faculties);
        }
    }
}
