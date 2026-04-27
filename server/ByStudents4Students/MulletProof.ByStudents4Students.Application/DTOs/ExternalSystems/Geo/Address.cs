using System.Text.Json.Serialization;

namespace MulletProof.ByStudents4Students.Application.DTOs.ExternalSystems.Geo
{
    public sealed class Address
    {
        [JsonPropertyName("city")] public string? City { get; set; }
        [JsonPropertyName("town")] public string? Town { get; set; }
        [JsonPropertyName("village")] public string? Village { get; set; }
        [JsonPropertyName("municipality")] public string? Municipality { get; set; }
        [JsonPropertyName("county")] public string? County { get; set; }
        [JsonPropertyName("state")] public string? State { get; set; }
        [JsonPropertyName("country")] public string? Country { get; set; }
        [JsonPropertyName("postcode")] public string? Postcode { get; set; }
    }
}