package nvb.dev.jsonintelligenceplatform.json.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

class JsonServiceTest {

    JsonService jsonService;

    @BeforeEach
    void setUp() {
        jsonService = new JsonService(new ObjectMapper());
    }

    @Test
    void shouldReturnTrueWhenJsonObjectIsValid() {
        String sampleData = "{\"id\": 1001, \"name\": \"John Doe\", \"age\": 20}";
        boolean valid = jsonService.validateJson(sampleData);
        Assertions.assertTrue(valid);
    }

    @Test
    void shouldReturnTrueWhenJsonArrayIsValid() {
        String sampleData = """
                [{"id": 1001, "name": "John Doe", "age": 30, "family": [
                  {"name": "Sara Wilde", "relation": "Wife", "age": 30},
                  {"name": "Jennifer Doe", "relation": "Daughter", "age": 4}
                ]}]""";
        boolean valid = jsonService.validateJson(sampleData);
        Assertions.assertTrue(valid);
    }

    @Test
    void shouldReturnFalseWhenJsonIsInvalid() {
        String sampleData = "{\"Name\": \"Erfan\", \"\"}";
        boolean valid = jsonService.validateJson(sampleData);
        Assertions.assertFalse(valid);
    }

    @Test
    void shouldReturnFalseWhenInputIsEmpty() {
        boolean valid = jsonService.validateJson("");
        Assertions.assertFalse(valid);
    }

    @Test
    void shouldReturnFalseWhenInputContainsOnlyWhitespace() {
        boolean valid = jsonService.validateJson("   ");
        Assertions.assertFalse(valid);
    }

    @Test
    void shouldReturnTrueWhenJsonLiteralIsNull() {
        boolean valid = jsonService.validateJson("null");
        Assertions.assertTrue(valid);
    }

    @Test
    void shouldFormatValidJson() {
        String simpleJson = "{\"name\": \"Erfan\", \"age\": 28, \"gender\": \"male\"}";
        String expectedFormattedJson = "{\r\n" +
                "  \"name\" : \"Erfan\",\r\n" +
                "  \"age\" : 28,\r\n" +
                "  \"gender\" : \"male\"\r\n" +
                "}";

        String actualFormattedJson = jsonService.formatJson(simpleJson);
        Assertions.assertEquals(expectedFormattedJson, actualFormattedJson);
    }

    @Test
    void shouldFormatNestedJson() {
        String simpleNestedJson = "{\"name\": \"Erfan\",\"age\": 28,\"address\": {\"city\": \"Berlin\",\"country\": \"Germany\"}}";
        String expectedFormattedJson = "{\r\n" +
                "  \"name\" : \"Erfan\",\r\n" +
                "  \"age\" : 28,\r\n" +
                "  \"address\" : {\r\n" +
                "    \"city\" : \"Berlin\",\r\n" +
                "    \"country\" : \"Germany\"\r\n" +
                "  }\r\n" +
                "}";

        String actualFormattedJson = jsonService.formatJson(simpleNestedJson);
        Assertions.assertEquals(expectedFormattedJson, actualFormattedJson);
    }

    @Test
    void shouldThrowExceptionWhenFormattingInvalidJson() {
        Assertions.assertThrows(JacksonException.class,
                () -> jsonService.formatJson(
                        "{\"name\": \"Erfan\",\"age\": 28,\"address\": {\"city\": \"Berlin\",\"country\": \"Germany\",}}")
        );
    }

    @Test
    void shouldThrowExceptionWhenFormattingEmptyInput() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> jsonService.formatJson(""));
    }

    @Test
    void shouldMinifyValidJson() {
        String simpleJson = "{\n" +
                "  \"name\": \"Erfan\",\n" +
                "  \"age\": 28,\n" +
                "  \"address\": {\n" +
                "    \"city\": \"Berlin\",\n" +
                "    \"country\": \"Germany\"\n" +
                "  }\n" +
                "}";

        String expectedMinifiedJson = "{\"name\":\"Erfan\",\"age\":28,\"address\":{\"city\":\"Berlin\",\"country\":\"Germany\"}}";

        String actualMinifiedJson = jsonService.minifyJson(simpleJson);
        Assertions.assertEquals(expectedMinifiedJson, actualMinifiedJson);
    }

    @Test
    void shouldThrowExceptionWhenMinifyingInvalidJson() {
        Assertions.assertThrows(JacksonException.class,
                () -> jsonService.minifyJson("{\n" +
                        "  \"name\": \"Erfan\",\n" +
                        "  \"age\": 28,\n" +
                        "  \"address\": {\n" +
                        "    \"city\": \"Berlin\",\n" +
                        "    \"country\": \"Germany\",\n" +
                        "  }\n" +
                        "}")
        );
    }

    @Test
    void shouldThrowExceptionWhenMinifyingEmptyInput() {
        Assertions.assertThrows(IllegalArgumentException.class,
                () -> jsonService.minifyJson("")
        );
    }

    @Test
    void shouldPreserveWhitespaceInsideStringValuesWhenMinifying() {
        String simpleJson = "{\n" +
                "  \"name\": \"Erfan\",\n" +
                "  \"age\": 28,\n" +
                "  \"address\": {\n" +
                "    \"city\": \"Berlin\",\n" +
                "    \"country\": \"Germany               \"\n" +
                "  }\n" +
                "}";

        String expectedMinifiedJson = "{\"name\":\"Erfan\",\"age\":28,\"address\":{\"city\":\"Berlin\",\"country\":\"Germany               \"}}";

        String actualMinifiedJson = jsonService.minifyJson(simpleJson);
        Assertions.assertEquals(expectedMinifiedJson, actualMinifiedJson);
    }
}