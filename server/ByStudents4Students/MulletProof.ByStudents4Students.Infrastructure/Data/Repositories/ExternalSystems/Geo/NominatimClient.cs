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
            //var url =
            //    $"search?format=jsonv2" +
            //    $"&countrycodes=rs" +
            //    $"&addressdetails=1" +
            //    $"&limit={limit}" +
            //    $"&q={Uri.EscapeDataString(query)}";

            //return await _http.GetFromJsonAsync<List<SearchResult>>(url, ct) ?? new();

            var url =
                $"search?format=jsonv2" +
                $"&countrycodes=rs" +
                $"&addressdetails=1" +
                $"&layer=address" +
                $"&featureType=settlement" +   // <= key part
                $"&dedupe=1" +
                $"&limit={limit}" +
                $"&q={Uri.EscapeDataString(query)}";

            using var resp = await _http.GetAsync(url, ct);
            Console.WriteLine($"Content-Length: {resp.Content.Headers.ContentLength}");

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
                $"&lat={lat.ToString(System.Globalization.CultureInfo.InvariantCulture)}" +
                $"&lon={lon.ToString(System.Globalization.CultureInfo.InvariantCulture)}";

            return await _http.GetFromJsonAsync<ReverseResult>(url, ct);
        }
    }
}