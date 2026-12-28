package nvb.dev.jsonintelligenceplatform.json.dto;

import jakarta.validation.constraints.NotBlank;

public record JavaGenerationRequest(@NotBlank String json, @NotBlank String packageName, @NotBlank String className) {
}
