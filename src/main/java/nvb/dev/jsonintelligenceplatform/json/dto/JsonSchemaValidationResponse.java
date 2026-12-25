package nvb.dev.jsonintelligenceplatform.json.dto;

import java.util.List;

public record JsonSchemaValidationResponse(boolean valid, List<JsonSchemaValidationError> errors) {
}
