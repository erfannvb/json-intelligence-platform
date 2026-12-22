package nvb.dev.jsonintelligenceplatform.json.service;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.JsonPath;
import com.jayway.jsonpath.Option;
import lombok.RequiredArgsConstructor;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonQueryRequest;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonQueryResponse;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JsonQueryService {

    private static final Configuration CONFIGURATION = Configuration.builder()
            .options(Option.ALWAYS_RETURN_LIST, Option.SUPPRESS_EXCEPTIONS)
            .build();

    private final ObjectMapper objectMapper;

    public JsonQueryResponse query(JsonQueryRequest request) {
        if (request == null)
            throw new IllegalArgumentException("Invalid request");

        String json = request.json();
        String expression = request.expression();

        if (StringUtils.isBlank(json))
            throw new IllegalArgumentException("JSON cannot be empty.");

        if (StringUtils.isBlank(expression))
            throw new IllegalArgumentException("Expression cannot be empty.");

        List<JsonNode> matches = new ArrayList<>();

        List<?> readJson = JsonPath.using(CONFIGURATION).parse(json).read(expression);
        for (Object value : readJson) {
            matches.add(objectMapper.valueToTree(value));
        }

        return new JsonQueryResponse(matches, matches.size());
    }

}
