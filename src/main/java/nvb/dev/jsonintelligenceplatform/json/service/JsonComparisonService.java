package nvb.dev.jsonintelligenceplatform.json.service;

import lombok.RequiredArgsConstructor;
import nvb.dev.jsonintelligenceplatform.json.dto.DifferenceType;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonDifference;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonDifferenceResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JsonComparisonService {

    private final ObjectMapper objectMapper;

    public JsonDifferenceResponse compare(String sourceJson, String targetJson) {
        if (StringUtils.isBlank(sourceJson))
            throw new IllegalArgumentException("Source JSON must not be empty.");

        if (StringUtils.isBlank(targetJson))
            throw new IllegalArgumentException("Target JSON must not be empty.");

        JsonNode sourceJsonNode = objectMapper.readTree(sourceJson);
        JsonNode targetJsonNode = objectMapper.readTree(targetJson);

        List<JsonDifference> differences = new ArrayList<>();

        if (sourceJsonNode.equals(targetJsonNode))
            return new JsonDifferenceResponse(true, differences);

        compareNodes(sourceJsonNode, targetJsonNode, "$", differences);

        return new JsonDifferenceResponse(false, differences);
    }

    private void compareNodes(JsonNode source, JsonNode target, String path, List<JsonDifference> differences) {
        if (source.equals(target))
            return;

        if (source.isObject() && target.isObject())
            compareObjects(source, target, path, differences);
        else if (source.isArray() && target.isArray())
            compareArrays(source, target, path, differences);
        else {
            differences.add(new JsonDifference(path, DifferenceType.MODIFIED, source, target));
        }
    }

    private void compareObjects(JsonNode source, JsonNode target, String path, List<JsonDifference> differences) {
        for (Map.Entry<String, JsonNode> entry : source.properties()) {
            String fieldName = entry.getKey();
            JsonNode sourceValue = entry.getValue();

            String currentPath = buildPropertyPath(path, fieldName);

            if (!target.has(fieldName)) {
                differences.add(new JsonDifference(
                        currentPath,
                        DifferenceType.REMOVED,
                        sourceValue,
                        null
                ));
            } else {
                compareNodes(sourceValue, target.get(fieldName), currentPath, differences);
            }
        }

        for (Map.Entry<String, JsonNode> entry : target.properties()) {
            String fieldName = entry.getKey();
            if (!source.has(fieldName)) {
                differences.add(new JsonDifference(
                        buildPropertyPath(path, fieldName),
                        DifferenceType.ADDED,
                        null,
                        entry.getValue()
                ));
            }
        }
    }

    private void compareArrays(JsonNode source, JsonNode target, String path, List<JsonDifference> differences) {
        int sourceSize = source.size();
        int targetSize = target.size();

        int commonSize = Math.min(sourceSize, targetSize);

        for (int i = 0; i < commonSize; i++) {
            compareNodes(source.get(i), target.get(i), path + "[" + i + "]", differences);
        }

        for (int i = commonSize; i < sourceSize; i++) {
            differences.add(new JsonDifference(
                    path + "[" + i + "]",
                    DifferenceType.REMOVED,
                    source.get(i),
                    null
            ));
        }

        for (int i = commonSize; i < targetSize; i++) {
            differences.add(new JsonDifference(
                    path + "[" + i + "]",
                    DifferenceType.ADDED,
                    null,
                    target.get(i)
            ));
        }
    }

    private String buildPropertyPath(String path, String fieldName) {
        String escapedFieldName = fieldName
                .replace("\\", "\\\\")
                .replace("'", "\\'");

        return path + "['" + escapedFieldName + "']";
    }

}
