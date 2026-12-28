package nvb.dev.jsonintelligenceplatform.json.controller;

import org.apache.commons.lang3.StringUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class JsonControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void shouldReturnValidResponseWhenJsonIsValid() throws Exception {
        String validJson = "{\"Name\": \"Erfan\", \"age\": 28}";
        mockMvc.perform(post("/api/v1/json/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.message").value("Valid JSON"));
    }

    @Test
    void shouldReturnInvalidResponseWhenJsonIsInvalid() throws Exception {
        String invalidJson = "{\"Name\": \"Erfan\", \"age\": 28,}";
        mockMvc.perform(post("/api/v1/json/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.message").value("Invalid JSON"));
    }

    @Test
    void shouldReturnBadRequestWhenValidatingWhitespaceOnlyInput() throws Exception {
        mockMvc.perform(post("/api/v1/json/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("    "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request validation failed."));
    }

    @Test
    void shouldReturnFormattedJsonWhenJsonIsValid() throws Exception {
        String json = "{\"Name\": \"Erfan\", \"age\": 28}";

        mockMvc.perform(post("/api/v1/json/format")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().string("{\r\n" +
                        "  \"Name\" : \"Erfan\",\r\n" +
                        "  \"age\" : 28\r\n" +
                        "}"));
    }

    @Test
    void shouldReturnBadRequestWhenFormattingInvalidJson() throws Exception {
        String invalidJson = "{\"Name\": \"Erfan\", \"age\": 28,}";

        mockMvc.perform(post("/api/v1/json/format")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("The provided JSON is invalid."));
    }

    @Test
    void shouldReturnBadRequestWhenFormattingEmptyInput() throws Exception {
        mockMvc.perform(post("/api/v1/json/format")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(StringUtils.EMPTY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request body is missing or unreadable."));
    }

    @Test
    void shouldReturnBadRequestWhenFormattingWhitespaceOnlyInput() throws Exception {
        mockMvc.perform(post("/api/v1/json/format")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("    "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request validation failed."));
    }

    @Test
    void shouldReturnMinifiedJsonWhenJsonIsValid() throws Exception {
        String json = "{\n" +
                "  \"Name\": \"Erfan\",\n" +
                "  \"age\": 28\n" +
                "}";

        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/plain;charset=UTF-8"))
                .andExpect(content().string("{\"Name\":\"Erfan\",\"age\":28}"));
    }

    @Test
    void shouldReturnBadRequestWhenMinifyingInvalidJson() throws Exception {
        String json = "{\n" +
                "  \"Name\": \"Erfan\",\n" +
                "  \"age\": 28,\n" +
                "}";

        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("The provided JSON is invalid."));
    }

    @Test
    void shouldReturnBadRequestWhenMinifyingEmptyInput() throws Exception {
        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(StringUtils.EMPTY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request body is missing or unreadable."));
    }

    @Test
    void shouldReturnBadRequestWhenMinifyingWhitespaceOnlyInput() throws Exception {
        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("      "))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Request validation failed."));
    }

    @Test
    void shouldCompareTwoJsonDocuments() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":\\"Alice\\",\\"age\\":28}",
                    "targetJson": "{\\"name\\":\\"Bob\\",\\"age\\":28}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identical").value(false))
                .andExpect(jsonPath("$.differences").isArray())
                .andExpect(jsonPath("$.differences.length()").value(1))
                .andExpect(jsonPath("$.differences[0].path").value("$['name']"))
                .andExpect(jsonPath("$.differences[0].type").value("MODIFIED"))
                .andExpect(jsonPath("$.differences[0].oldValue").value("Alice"))
                .andExpect(jsonPath("$.differences[0].newValue").value("Bob"));
    }

    @Test
    void shouldReturnIdenticalWhenComparingIdenticalJsonDocuments() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":\\"Alice\\",\\"age\\":28}",
                    "targetJson": "{\\"age\\":28,\\"name\\":\\"Alice\\"}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identical").value(true))
                .andExpect(jsonPath("$.differences").isEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenSourceJsonIsMissing() throws Exception {
        String request = """
                {
                    "targetJson": "{\\"name\\":\\"Alice\\"}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists());
    }

    @Test
    void shouldReturnBadRequestWhenTargetJsonIsMissing() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":\\"Alice\\"}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenSourceJsonIsBlank() throws Exception {
        String request = """
                {
                    "sourceJson": "   ",
                    "targetJson": "{\\"name\\":\\"Alice\\"}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenTargetJsonIsBlank() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":\\"Alice\\"}",
                    "targetJson": "   "
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenSourceJsonIsInvalid() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":}",
                    "targetJson": "{\\"name\\":\\"Alice\\"}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenTargetJsonIsInvalid() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":\\"Alice\\"}",
                    "targetJson": "{\\"name\\":}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsMalformed() throws Exception {
        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsEmpty() throws Exception {
        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"));
    }

    @Test
    void shouldDistinguishExplicitNullFromMissingProperty() throws Exception {
        String request = """
                {
                    "sourceJson": "{\\"name\\":null}",
                    "targetJson": "{}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/compare")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identical").value(false))
                .andExpect(jsonPath("$.differences.length()").value(1))
                .andExpect(jsonPath("$.differences[0].path").value("$['name']"))
                .andExpect(jsonPath("$.differences[0].type").value("REMOVED"))
                .andExpect(jsonPath("$.differences[0].oldValue").value(nullValue()))
                .andExpect(jsonPath("$.differences[0].newValue").value(nullValue()));
    }

    @Test
    void shouldReturnMultipleMatchesWhenQueryIsSuccessful() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Alice\\"},{\\"name\\":\\"Bob\\"},{\\"name\\":\\"Charlie\\"}]}",
                  "expression": "$.users[*].name"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.matchCount").value(3))
                .andExpect(jsonPath("$.matches[0]").value("Alice"))
                .andExpect(jsonPath("$.matches[1]").value("Bob"))
                .andExpect(jsonPath("$.matches[2]").value("Charlie"))
                .andExpect(jsonPath("$.matches", hasSize(3)));
    }

    @Test
    void shouldReturnEmptyMatchesWhenQueryFindsNoResults() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}",
                  "expression": "$.users[*].email"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.matchCount").value(0))
                .andExpect(jsonPath("$.matches").isEmpty());
    }

    @Test
    void shouldReturnSingleMatchWhenQueryFindsOneResult() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}",
                  "expression": "$.users[1].name"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.matchCount").value(1))
                .andExpect(jsonPath("$.matches").value("Shayan"));
    }

    @Test
    void shouldReturnBadRequestWhenExpressionIsInvalid() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}",
                  "expression": "[]"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenJsonDocumentIsInvalid() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}",
                  "expression": "[]"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenRequestBodyIsMissing() throws Exception {
        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenJsonFieldIsMissing() throws Exception {
        String request = """
                {
                  "expression": "$.users[1].name"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenExpressionFieldIsMissing() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenJsonFieldIsBlank() throws Exception {
        String request = """
                {
                  "json": "   ",
                  "expression": "$.users[*].name"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnBadRequestWhenExpressionIsBlank() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}",
                  "expression": "   "
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.statusCode").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturnSingleObjectMatchWhenQuerySelectsObject() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"id\\":1,\\"name\\":\\"Erfan\\"},{\\"id\\":2,\\"name\\":\\"Shayan\\"}]}",
                  "expression": "$.users[0]"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.matchCount").value(1))
                .andExpect(jsonPath("$.matches").isArray())
                .andExpect(jsonPath("$.matches", hasSize(1)))
                .andExpect(jsonPath("$.matches[0].id").value(1))
                .andExpect(jsonPath("$.matches[0].name").value("Erfan"));
    }

    @Test
    void shouldReturnSingleArrayMatchWhenQuerySelectsArray() throws Exception {
        String request = """
                {
                  "json": "{\\"users\\":[{\\"name\\":\\"Erfan\\"},{\\"name\\":\\"Shayan\\"}]}",
                  "expression": "$.users"
                }
                """;

        mockMvc.perform(post("/api/v1/json/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.matchCount").value(1))
                .andExpect(jsonPath("$.matches").isArray())
                .andExpect(jsonPath("$.matches", hasSize(1)))
                .andExpect(jsonPath("$.matches[0]").isArray())
                .andExpect(jsonPath("$.matches[0]", hasSize(2)))
                .andExpect(jsonPath("$.matches[0][0].name").value("Erfan"))
                .andExpect(jsonPath("$.matches[0][1].name").value("Shayan"));
    }

    @Test
    void shouldReturnOkWhenJsonMatchesSchema() throws Exception {
        String request = """
                {
                  "json": "{\\"name\\":\\"Erfan\\",\\"age\\":28,\\"active\\":true}",
                  "schema": "{\\"type\\":\\"object\\",\\"properties\\":{\\"name\\":{\\"type\\":\\"string\\"},\\"age\\":{\\"type\\":\\"integer\\",\\"minimum\\":18},\\"active\\":{\\"type\\":\\"boolean\\"}},\\"required\\":[\\"name\\",\\"age\\",\\"active\\"],\\"additionalProperties\\":false}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/schema/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(true))
                .andExpect(jsonPath("$.errors", empty()));
    }

    @Test
    void shouldReturnInvalidWhenJsonViolatesSchema() throws Exception {
        String request = """
                {
                  "json": "{\\"name\\":\\"Erfan\\",\\"age\\":15,\\"active\\":true}",
                  "schema": "{\\"type\\":\\"object\\",\\"properties\\":{\\"name\\":{\\"type\\":\\"string\\"},\\"age\\":{\\"type\\":\\"integer\\",\\"minimum\\":18},\\"active\\":{\\"type\\":\\"boolean\\"}},\\"required\\":[\\"name\\",\\"age\\",\\"active\\"],\\"additionalProperties\\":false}"
                }
                """;

        mockMvc.perform(post("/api/v1/json/schema/validate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valid").value(false))
                .andExpect(jsonPath("$.errors").isNotEmpty())
                .andExpect(jsonPath("$.errors[0].path").value("/age"))
                .andExpect(jsonPath("$.errors[0].keyword").value("minimum"));
    }
}