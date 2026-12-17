package nvb.dev.jsonintelligenceplatform.json.dto;

public record ErrorResponse(int statusCode, String error, String message) {
}
