package nvb.dev.jsonintelligenceplatform.json.dto;

import jakarta.validation.constraints.NotBlank;

public record JsonSchemaValidationRequest(@NotBlank String json, @NotBlank String schema) {
}
