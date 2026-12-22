package nvb.dev.jsonintelligenceplatform.json.dto;

import tools.jackson.databind.JsonNode;

public record JsonDifference(String path, DifferenceType type, JsonNode oldValue, JsonNode newValue) {
}
