using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.Interfaces.Services;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/category")]
    public class CategoryController : Controller
    {
        private readonly ICategoryService _categoryService;

        public CategoryController(ICategoryService categoryService)
        {
            _categoryService = categoryService;
        }

        [HttpGet]
        public async Task<IActionResult> GetAllCategories()
        {
            var categories = await _categoryService.GetAllCategoriesAsync();

            return Ok(categories);
        }

        [HttpGet("{categoryId}/options")]
        public async Task<IActionResult> GetOptionsByCategoryId(int categoryId)
        {
            var options = await _categoryService.GetOptionsByCategoryIdAsync(categoryId);

            if (options == null)
                return BadRequest(new { Message = "Invalid categoryId." });

            return Ok(options);
        }
    }
}
