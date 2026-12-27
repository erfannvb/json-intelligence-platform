package nvb.dev.jsonintelligenceplatform.json.service;

import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonSchemaValidationRequest;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonSchemaValidationResponse;
import nvb.dev.jsonintelligenceplatform.json.exception.InvalidJsonException;
import nvb.dev.jsonintelligenceplatform.json.exception.InvalidJsonSchemaException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JsonSchemaValidationServiceTest {

    JsonSchemaValidationService jsonSchemaValidationService;

    @BeforeEach
    void setUp() {
        ObjectMapper objectMapper = new ObjectMapper();
        SchemaRegistry schemaRegistry = SchemaRegistry.withDefaultDialect(SpecificationVersion.DRAFT_2020_12);
        jsonSchemaValidationService = new JsonSchemaValidationService(objectMapper, schemaRegistry);
    }

    @Test
    void shouldReturnValidWhenJsonMatchesSchema() {
        String json = """
                {
                  "name": "Erfan",
                  "age": 28,
                  "active": true
                }
                """;

        String schema = """
                {
                  "$schema": "https://json-schema.org/draft/2020-12/schema",
                  "type": "object",
                  "properties": {
                    "name": {
                      "type": "string"
                    },
                    "age": {
                      "type": "integer",
                      "minimum": 18
                    },
                    "active": {
                      "type": "boolean"
                    }
                  },
                  "required": ["name", "age", "active"],
                  "additionalProperties": false
                }
                """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isTrue();
        assertThat(response.errors()).isNotNull();
        assertThat(response.errors().isEmpty()).isTrue();
    }

    @Test
    void shouldReturnInvalidWhenJsonViolatesSchema() {
        String json = """
                {
                  "name": "Erfan",
                  "age": 16,
                  "active": true
                }
                """;

        String schema = """
                {
                  "$schema": "https://json-schema.org/draft/2020-12/schema",
                  "type": "object",
                  "properties": {
                    "name": {
                      "type": "string"
                    },
                    "age": {
                      "type": "integer",
                      "minimum": 18
                    },
                    "active": {
                      "type": "boolean"
                    }
                  },
                  "required": ["name", "age", "active"],
                  "additionalProperties": false
                }
                """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors()).isNotNull().isNotEmpty();
        assertThat(response.errors().getFirst().keyword()).isEqualTo("minimum");
        assertThat(response.errors().getFirst().path()).isEqualTo("/age");
    }

    @Test
    void shouldThrowInvalidJsonExceptionWhenJsonIsMalformed() {
        String json = """
                {
                  "name": "Erfan",
                  "age": 28,
                """;

        String schema = """
                {
                  "type": "object",
                  "properties": {
                    "name": {
                      "type": "string"
                    }
                  }
                }
                """;

        assertThatThrownBy(() ->
                jsonSchemaValidationService.validateSchema(new JsonSchemaValidationRequest(json, schema)))
                .isInstanceOf(InvalidJsonException.class)
                .hasCauseInstanceOf(JacksonException.class)
                .hasMessage("The provided JSON document is malformed.");
    }

    @Test
    void shouldThrowInvalidJsonSchemaExceptionWhenSchemaIsMalformed() {
        String json = """
                {
                  "name": "Erfan"
                }
                """;

        String schema = """
                {
                  "type": "object",
                  "properties":
                """;

        assertThatThrownBy(() -> jsonSchemaValidationService.validateSchema(new JsonSchemaValidationRequest(json, schema)))
                .isInstanceOf(InvalidJsonSchemaException.class)
                .hasMessage("The provided JSON schema is malformed.");
    }

    @Test
    void shouldReturnInvalidWhenRequiredPropertyIsMissing() {
        String json = """
            {
              "name": "Erfan",
              "active": true
            }
            """;

        String schema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "properties": {
                "name": {"type": "string"},
                "age": {"type": "integer", "minimum": 18},
                "active": {"type": "boolean"}
              },
              "required": ["name", "age", "active"],
              "additionalProperties": false
            }
            """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors()).isNotEmpty();
        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.keyword()).isEqualTo("required");
                    assertThat(error.path()).isEqualTo("/age");
                });
    }

    @Test
    void shouldReturnInvalidWhenPropertyHasWrongType() {
        String json = """
            {
              "name": 123,
              "age": 28,
              "active": true
            }
            """;

        String schema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "properties": {
                "name": {"type": "string"},
                "age": {"type": "integer", "minimum": 18},
                "active": {"type": "boolean"}
              },
              "required": ["name", "age", "active"],
              "additionalProperties": false
            }
            """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.keyword()).isEqualTo("type");
                    assertThat(error.path()).isEqualTo("/name");
                });
    }

    @Test
    void shouldReturnInvalidWhenAdditionalPropertyExists() {
        String json = """
            {
              "name": "Erfan",
              "age": 28,
              "active": true,
              "email": "erfan@example.com"
            }
            """;

        String schema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "properties": {
                "name": {"type": "string"},
                "age": {"type": "integer", "minimum": 18},
                "active": {"type": "boolean"}
              },
              "required": ["name", "age", "active"],
              "additionalProperties": false
            }
            """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.keyword()).isEqualTo("additionalProperties");
                    assertThat(error.path()).isIn("", "/");
                });
    }

    @Test
    void shouldReturnMultipleErrorsWhenJsonHasMultipleViolations() {
        String json = """
            {
              "name": 123,
              "age": 16,
              "active": "yes"
            }
            """;

        String schema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "properties": {
                "name": {"type": "string"},
                "age": {"type": "integer", "minimum": 18},
                "active": {"type": "boolean"}
              },
              "required": ["name", "age", "active"],
              "additionalProperties": false
            }
            """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors()).hasSize(3);

        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.path()).isEqualTo("/name");
                    assertThat(error.keyword()).isEqualTo("type");
                });

        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.path()).isEqualTo("/age");
                    assertThat(error.keyword()).isEqualTo("minimum");
                });

        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.path()).isEqualTo("/active");
                    assertThat(error.keyword()).isEqualTo("type");
                });
    }

    @Test
    void shouldEscapeSpecialCharactersInRequiredPropertyPath() {
        String json = """
            {}
            """;

        String schema = """
            {
              "$schema": "https://json-schema.org/draft/2020-12/schema",
              "type": "object",
              "required": ["a/b~c"]
            }
            """;

        JsonSchemaValidationResponse response = jsonSchemaValidationService
                .validateSchema(new JsonSchemaValidationRequest(json, schema));

        assertThat(response.valid()).isFalse();
        assertThat(response.errors())
                .anySatisfy(error -> {
                    assertThat(error.keyword()).isEqualTo("required");
                    assertThat(error.path()).isEqualTo("/a~1b~0c");
                });
    }
}