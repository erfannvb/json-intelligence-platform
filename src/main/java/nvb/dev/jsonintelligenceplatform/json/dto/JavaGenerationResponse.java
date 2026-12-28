package nvb.dev.jsonintelligenceplatform.json.dto;

import java.util.List;

public record JavaGenerationResponse(String rootClassName, String packageName, List<GeneratedJavaClass> generatedClasses) {
}
