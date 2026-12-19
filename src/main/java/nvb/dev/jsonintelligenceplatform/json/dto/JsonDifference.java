package nvb.dev.jsonintelligenceplatform.json.dto;

public record JsonDifference(String path, DifferenceType type, Object oldValue, Object newValue) {
}
