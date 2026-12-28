package nvb.dev.jsonintelligenceplatform.json.dto;

import java.util.Set;

public record JavaTypeMapping(String javaType, Set<String> imports, String nestedClassName) {
}
