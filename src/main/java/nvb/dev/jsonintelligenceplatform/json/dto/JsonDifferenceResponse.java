package nvb.dev.jsonintelligenceplatform.json.dto;

import java.util.List;

public record JsonDifferenceResponse(boolean identical, List<JsonDifference> differences) {
}
