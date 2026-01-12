using MulletProof.ByStudents4Students.Application.DTOs.ExternalSystems.Geo;
using System.Net;
using System.Net.Http.Json;
using System.Text.Json;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Repositories.ExternalSystems.Geo
{
    public class NominatimClient
    {
        private readonly HttpClient _http;

        public NominatimClient(HttpClient http)
        {
            _http = http;
        }

        public async Task<List<SearchResult>> SearchAsync(string query, int limit, CancellationToken ct)
        {
            if (string.IsNullOrWhiteSpace(query))
                return new();

            limit = Math.Clamp(limit, 1, 50);

            var url =
                $"search?format=jsonv2" +
                $"&countrycodes=rs" +
                $"&addressdetails=1" +
                $"&namedetails=1" +
                $"&dedupe=1" +
                $"&limit={limit}" +
                $"&q={Uri.EscapeDataString(query)}";

            using var req = new HttpRequestMessage(HttpMethod.Get, url);

            req.Headers.TryAddWithoutValidation("Accept-Language", "en");  

            using var resp = await _http.SendAsync(req, ct);
            var body = await resp.Content.ReadAsStringAsync(ct);

            if (resp.StatusCode == HttpStatusCode.TooManyRequests)
                return new();

            if (!resp.IsSuccessStatusCode)
                throw new HttpRequestException($"Nominatim failed: {(int)resp.StatusCode} {resp.ReasonPhrase}. Body: {body}");

            return JsonSerializer.Deserialize<List<SearchResult>>(
                body,
                new JsonSerializerOptions { PropertyNameCaseInsensitive = true }
            ) ?? new();
        }

        public async Task<ReverseResult?> ReverseAsync(double lat, double lon, CancellationToken ct)
        {
            var url =
                $"reverse?format=jsonv2" +
                $"&addressdetails=1" +
                $"&zoom=18" + 
                $"&namedetails=1" + 
                $"&extratags=1" + 
                $"&lat={lat.ToString(System.Globalization.CultureInfo.InvariantCulture)}" +
                $"&lon={lon.ToString(System.Globalization.CultureInfo.InvariantCulture)}";

            using var req = new HttpRequestMessage(HttpMethod.Get, url);

            req.Headers.TryAddWithoutValidation("Accept-Language", "en");

            using var resp = await _http.SendAsync(req, ct);

            if (resp.StatusCode == HttpStatusCode.TooManyRequests)
                return null;

            resp.EnsureSuccessStatusCode();
            return await resp.Content.ReadFromJsonAsync<ReverseResult>(cancellationToken: ct);
        }
    }
}