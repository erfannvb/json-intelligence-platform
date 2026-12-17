package nvb.dev.jsonintelligenceplatform.json.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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
}