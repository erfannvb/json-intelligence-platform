package nvb.dev.jsonintelligenceplatform.json.service;

import com.networknt.schema.Error;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaException;
import com.networknt.schema.SchemaRegistry;
import lombok.RequiredArgsConstructor;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonSchemaValidationError;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonSchemaValidationRequest;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonSchemaValidationResponse;
import nvb.dev.jsonintelligenceplatform.json.exception.InvalidJsonException;
import nvb.dev.jsonintelligenceplatform.json.exception.InvalidJsonSchemaException;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JsonSchemaValidationService {

    private final ObjectMapper objectMapper;
    private final SchemaRegistry schemaRegistry;

    public JsonSchemaValidationResponse validateSchema(JsonSchemaValidationRequest request) {
        String json = request.json();
        String schema = request.schema();

        JsonNode jsonNode;
        try {
            jsonNode = objectMapper.readTree(json);
        } catch (JacksonException e) {
            throw new InvalidJsonException("The provided JSON document is malformed.", e);
        }

        Schema compiledSchema;
        try {
            compiledSchema = schemaRegistry.getSchema(schema);
        } catch (SchemaException | JacksonException e) {
            throw new InvalidJsonSchemaException("The provided JSON schema is malformed.", e);
        }

        List<Error> validationErrors = compiledSchema.validate(jsonNode);

        List<JsonSchemaValidationError> jsonSchemaValidationErrors = validationErrors.stream()
                .map(error -> new JsonSchemaValidationError(
                        resolveErrorPath(error),
                        error.getMessage(),
                        error.getKeyword()
                )).toList();

        boolean valid = jsonSchemaValidationErrors.isEmpty();

        return new JsonSchemaValidationResponse(valid, jsonSchemaValidationErrors);
    }

    private String resolveErrorPath(Error error) {
        String parentPath = error.getInstanceLocation().toString();

        String keyword = error.getKeyword();
        if (!keyword.equals("required"))
            return parentPath;

        String property = error.getProperty();
        if (property == null)
            throw new IllegalStateException("Property is null.");

        String escapedProperty = property.replace("~", "~0")
                .replace("/", "~1");

        if (parentPath.equals("/"))
            return "/" + escapedProperty;

        return parentPath + "/" + escapedProperty;
    }

}
