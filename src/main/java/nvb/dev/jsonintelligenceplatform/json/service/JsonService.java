package nvb.dev.jsonintelligenceplatform.json.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class JsonService {

    private final ObjectMapper objectMapper;

    public boolean validateJson(String rawJson) {
        if (StringUtils.isBlank(rawJson))
            return false;

        try {
            objectMapper.readTree(rawJson);
            return true;
        } catch (JacksonException e) {
            return false;
        }
    }

    public String formatJson(String rawJson) {
        if (StringUtils.isBlank(rawJson))
            throw new IllegalArgumentException("JSON input must not be empty.");

        JsonNode jsonNode = objectMapper.readTree(rawJson);
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
    }

    public String minifyJson(String rawJson) {
        if (StringUtils.isBlank(rawJson))
            throw new IllegalArgumentException("JSON input must not be empty.");

        JsonNode jsonNode = objectMapper.readTree(rawJson);
        return objectMapper.writeValueAsString(jsonNode);
    }

}
