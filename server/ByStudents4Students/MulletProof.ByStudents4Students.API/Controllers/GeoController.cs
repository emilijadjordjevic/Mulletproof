using Microsoft.AspNetCore.Mvc;
using MulletProof.ByStudents4Students.Application.DTOs.Geo;
using MulletProof.ByStudents4Students.Application.Interfaces.Services.Geo;

namespace MulletProof.ByStudents4Students.API.Controllers
{
    [ApiController]
    [Route("api/geo")]
    public class GeoController : Controller
    {
        private readonly IGeoService _geo;

        public GeoController(IGeoService geo)
        {
            _geo = geo;
        }

        [HttpGet("cities")]
        public async Task<ActionResult<IReadOnlyList<CitySuggestionDto>>> Cities(
        [FromQuery] string query,
        [FromQuery] int limit = 10,
        CancellationToken ct = default)
        {
            var items = await _geo.SearchCitiesAsync(query, limit, ct);
            return Ok(items);
        }

        [HttpGet("reverse")]
        public async Task<ActionResult<ReverseGeocodeDto>> Reverse(
            [FromQuery] double lat,
            [FromQuery] double lon,
            CancellationToken ct = default)
        {
            var dto = await _geo.ReverseAsync(lat, lon, ct);
            if (dto == null) return BadRequest("Invalid coordinates or no result.");
            return Ok(dto);
        }
    }
}