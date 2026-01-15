using MulletProof.ByStudents4Students.Application.DTOs.Geo;
using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace MulletProof.ByStudents4Students.Application.Interfaces.Services.Geo
{
    public interface IGeoService
    {
        public Task<IReadOnlyList<CitySuggestionDto>> SearchCitiesAsync(string query, int limit, CancellationToken ct = default);
        public Task<ReverseGeocodeDto?> ReverseAsync(double lat, double lon, CancellationToken ct = default);
    }
}
