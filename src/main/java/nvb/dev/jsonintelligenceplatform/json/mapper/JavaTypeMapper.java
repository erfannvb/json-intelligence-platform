package nvb.dev.jsonintelligenceplatform.json.mapper;

import nvb.dev.jsonintelligenceplatform.json.dto.JavaTypeMapping;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ArrayNode;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class JavaTypeMapper {

    public JavaTypeMapping mapType(JsonNode node, String propertyName, String parentClassName) {
        if (node.isString())
            return new JavaTypeMapping("String", Collections.emptySet(), null);

        if (node.isIntegralNumber()) {
            long numberValue = node.asLong();
            if (numberValue >= Integer.MIN_VALUE && numberValue <= Integer.MAX_VALUE) {
                return new JavaTypeMapping("Integer", Collections.emptySet(), null);
            } else {
                return new JavaTypeMapping("Long", Collections.emptySet(), null);
            }
        }

        if (node.isFloatingPointNumber())
            return new JavaTypeMapping("BigDecimal", Set.of("java.math.BigDecimal"), null);

        if (node.isBoolean())
            return new JavaTypeMapping("Boolean", Collections.emptySet(), null);

        if (node.isNull())
            return new JavaTypeMapping(null, Collections.emptySet(), null);

        if (node.isObject()) {
            String capitalizedPropertyName = propertyName.substring(0, 1).toUpperCase() + propertyName.substring(1);
            return new JavaTypeMapping(capitalizedPropertyName, Collections.emptySet(), capitalizedPropertyName);
        }

        if (node.isArray()) {
            ArrayNode array = node.asArray();
            if (array.isEmpty())
                return new JavaTypeMapping(null, Collections.emptySet(), null);

            JsonNode firstElement = array.get(0);
            JavaTypeMapping elementMapping = mapType(firstElement, propertyName, parentClassName);

            Set<String> finalImports = new HashSet<>(elementMapping.imports());
            finalImports.add("java.util.List");
            return new JavaTypeMapping(
                    "List<" + elementMapping.javaType() + ">",
                    finalImports,
                    elementMapping.nestedClassName()
            );
        }

        return null;
    }

}
