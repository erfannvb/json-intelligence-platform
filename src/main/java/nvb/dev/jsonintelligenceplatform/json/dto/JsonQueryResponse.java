package nvb.dev.jsonintelligenceplatform.json.dto;

import tools.jackson.databind.JsonNode;

import java.util.List;

public record JsonQueryResponse(List<JsonNode> matches, int matchCount) {
}
