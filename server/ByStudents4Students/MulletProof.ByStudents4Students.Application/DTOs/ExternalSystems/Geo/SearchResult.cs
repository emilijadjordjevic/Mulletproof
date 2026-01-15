using System.Text.Json.Serialization;

namespace MulletProof.ByStudents4Students.Application.DTOs.ExternalSystems.Geo
{
    public sealed class SearchResult
    {
        [JsonPropertyName("place_id")] public long? PlaceId { get; set; }
        [JsonPropertyName("osm_id")] public long? OsmId { get; set; }
        [JsonPropertyName("osm_type")] public string? OsmType { get; set; } // node/way/relation
        [JsonPropertyName("lat")] public string? Lat { get; set; }
        [JsonPropertyName("lon")] public string? Lon { get; set; }
        [JsonPropertyName("name")] public string? Name { get; set; }
        [JsonPropertyName("display_name")] public string? DisplayName { get; set; }
        [JsonPropertyName("type")] public string? Type { get; set; } // city/town/village/...
    }
}