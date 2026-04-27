using System.Net;
using System.Text.Json.Serialization;

namespace MulletProof.ByStudents4Students.Application.DTOs.ExternalSystems.Geo
{
    public sealed class ReverseResult
    {
        [JsonPropertyName("lat")] public string? Lat { get; set; }
        [JsonPropertyName("lon")] public string? Lon { get; set; }
        [JsonPropertyName("display_name")] public string? DisplayName { get; set; }
        [JsonPropertyName("address")] public Address? Address { get; set; }
    }
}