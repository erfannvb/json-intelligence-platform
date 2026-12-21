package nvb.dev.jsonintelligenceplatform.json.service;

import nvb.dev.jsonintelligenceplatform.json.dto.DifferenceType;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonDifference;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonDifferenceResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.*;

class JsonComparisonServiceTest {

    JsonComparisonService jsonComparisonService;

    @BeforeEach
    void setUp() {
        jsonComparisonService = new JsonComparisonService(new ObjectMapper());
    }

    @Test
    void shouldReturnIdenticalWhenJsonDocumentsHaveSameContent() {
        String source = """
                {
                    "name": "Erfan",
                    "age": 28
                }
                """;

        String target = """
                {
                    "age": 28,
                    "name": "Erfan"
                }
                """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertTrue(response.identical());
        assertTrue(response.differences().isEmpty());
    }

    @Test
    void shouldDetectModifiedProperty() {
        String source = """
            {
                "name": "Erfan",
                "age": 28
            }
            """;

        String target = """
            {
                "name": "Erfan",
                "age": 29
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['age']", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals(28, ((JsonNode) difference.oldValue()).intValue());
        assertEquals(29, ((JsonNode) difference.newValue()).intValue());
    }

    @Test
    void shouldDetectAddedProperty() {
        String source = """
            {
                "name": "Erfan"
            }
            """;

        String target = """
            {
                "name": "Erfan",
                "age": 28
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['age']", difference.path());
        assertEquals(DifferenceType.ADDED, difference.type());
        assertNull(difference.oldValue());
        assertEquals(28, ((JsonNode) difference.newValue()).intValue());
    }

    @Test
    void shouldDetectRemovedProperty() {
        String source = """
            {
                "name": "Erfan",
                "age": 28
            }
            """;

        String target = """
            {
                "name": "Erfan"
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['age']", difference.path());
        assertEquals(DifferenceType.REMOVED, difference.type());
        assertEquals(28, ((JsonNode) difference.oldValue()).intValue());
        assertNull(difference.newValue());
    }

    @Test
    void shouldDetectDifferencesInNestedObjects() {
        String source = """
            {
                "name": "Erfan",
                "address": {
                    "city": "Berlin",
                    "country": "Germany"
                }
            }
            """;

        String target = """
            {
                "name": "Erfan",
                "address": {
                    "city": "Munich",
                    "postalCode": 80331
                }
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(3, response.differences().size());

        assertTrue(response.differences().stream().anyMatch(d ->
                d.path().equals("$['address']['city']")
                        && d.type() == DifferenceType.MODIFIED));

        assertTrue(response.differences().stream().anyMatch(d ->
                d.path().equals("$['address']['country']")
                        && d.type() == DifferenceType.REMOVED));

        assertTrue(response.differences().stream().anyMatch(d ->
                d.path().equals("$['address']['postalCode']")
                        && d.type() == DifferenceType.ADDED));
    }

    @Test
    void shouldDetectModifiedArrayElement() {
        String source = """
            {
                "skills": ["Java", "Spring", "SQL"]
            }
            """;

        String target = """
            {
                "skills": ["Java", "Spring Boot", "SQL"]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['skills'][1]", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals("Spring", ((JsonNode) difference.oldValue()).stringValue());
        assertEquals("Spring Boot", ((JsonNode) difference.newValue()).stringValue());
    }

    @Test
    void shouldDetectAddedArrayElement() {
        String source = """
            {
                "skills": ["Java", "Spring"]
            }
            """;

        String target = """
            {
                "skills": ["Java", "Spring", "SQL"]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['skills'][2]", difference.path());
        assertEquals(DifferenceType.ADDED, difference.type());
        assertNull(difference.oldValue());
        assertEquals("SQL", ((JsonNode) difference.newValue()).stringValue());
    }

    @Test
    void shouldDetectRemovedArrayElement() {
        String source = """
            {
                "skills": ["Java", "Spring", "SQL"]
            }
            """;

        String target = """
            {
                "skills": ["Java", "Spring"]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['skills'][2]", difference.path());
        assertEquals(DifferenceType.REMOVED, difference.type());
        assertEquals("SQL", ((JsonNode) difference.oldValue()).stringValue());
        assertNull(difference.newValue());
    }

    @Test
    void shouldDetectDifferencesInObjectsInsideArrays() {
        String source = """
            {
                "users": [
                    {
                        "id": 1,
                        "name": "Alice"
                    },
                    {
                        "id": 2,
                        "name": "Bob"
                    }
                ]
            }
            """;

        String target = """
            {
                "users": [
                    {
                        "id": 1,
                        "name": "Alice"
                    },
                    {
                        "id": 2,
                        "name": "Robert"
                    }
                ]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['users'][1]['name']", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals("Bob", ((JsonNode) difference.oldValue()).stringValue());
        assertEquals("Robert", ((JsonNode) difference.newValue()).stringValue());
    }

    @Test
    void shouldDistinguishNullValueFromMissingProperty() {
        String source = """
            {
                "name": null
            }
            """;

        String target = """
            {}
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['name']", difference.path());
        assertEquals(DifferenceType.REMOVED, difference.type());

        assertNotNull(difference.oldValue());
        assertTrue(((JsonNode) difference.oldValue()).isNull());

        assertNull(difference.newValue());
    }

    @Test
    void shouldHandlePropertyNamesContainingDots() {
        String source = """
            {
                "user.name": "Alice"
            }
            """;

        String target = """
            {
                "user.name": "Bob"
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['user.name']", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals("Alice", ((JsonNode) difference.oldValue()).stringValue());
        assertEquals("Bob", ((JsonNode) difference.newValue()).stringValue());
    }

    @Test
    void shouldDetectChangesInJsonNodeTypes() {
        String source = """
            {
                "age": 28
            }
            """;

        String target = """
            {
                "age": "28"
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['age']", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());

        JsonNode oldValue = (JsonNode) difference.oldValue();
        JsonNode newValue = (JsonNode) difference.newValue();

        assertTrue(oldValue.isNumber());
        assertTrue(newValue.isString());
    }

    @Test
    void shouldDetectModifiedRootPrimitiveValues() {
        String source = "\"Java\"";
        String target = "\"Python\"";

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals("Java", ((JsonNode) difference.oldValue()).stringValue());
        assertEquals("Python", ((JsonNode) difference.newValue()).stringValue());
    }

    @Test
    void shouldRejectBlankSourceJson() {
        String target = """
            {"name": "Alice"}
            """;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jsonComparisonService.compare("   ", target)
        );

        assertEquals("Source JSON must not be empty.", exception.getMessage());
    }

    @Test
    void shouldRejectBlankTargetJson() {
        String source = """
            {"name": "Alice"}
            """;

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jsonComparisonService.compare(source, "   ")
        );

        assertEquals("Target JSON must not be empty.", exception.getMessage());
    }

    @Test
    void shouldRejectMalformedSourceJson() {
        String source = """
            {"name": "Alice"
            """;

        String target = """
            {"name": "Bob"}
            """;

        assertThrows(
                JacksonException.class,
                () -> jsonComparisonService.compare(source, target)
        );
    }

    @Test
    void shouldRejectMalformedTargetJson() {
        String source = """
            {"name": "Alice"}
            """;

        String target = """
            {"name": "Bob"
            """;

        assertThrows(
                JacksonException.class,
                () -> jsonComparisonService.compare(source, target)
        );
    }

    @Test
    void shouldDetectDifferencesInNestedArrays() {
        String source = """
            {
                "matrix": [
                    [1, 2],
                    [3, 4]
                ]
            }
            """;

        String target = """
            {
                "matrix": [
                    [1, 2],
                    [3, 5]
                ]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$['matrix'][1][1]", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertEquals(4, ((JsonNode) difference.oldValue()).intValue());
        assertEquals(5, ((JsonNode) difference.newValue()).intValue());
    }

    @Test
    void shouldDetectDifferentRootNodeTypes() {
        String source = "[1, 2, 3]";
        String target = """
            {
                "numbers": [1, 2, 3]
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(1, response.differences().size());

        JsonDifference difference = response.differences().getFirst();

        assertEquals("$", difference.path());
        assertEquals(DifferenceType.MODIFIED, difference.type());
        assertTrue(((JsonNode) difference.oldValue()).isArray());
        assertTrue(((JsonNode) difference.newValue()).isObject());
    }

    @Test
    void shouldIgnorePropertyOrderInNestedObjects() {
        String source = """
            {
                "user": {
                    "name": "Alice",
                    "age": 28
                }
            }
            """;

        String target = """
            {
                "user": {
                    "age": 28,
                    "name": "Alice"
                }
            }
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertTrue(response.identical());
        assertTrue(response.differences().isEmpty());
    }

    @Test
    void shouldConsiderArrayElementOrderDuringComparison() {
        String source = """
            ["Java", "Spring", "SQL"]
            """;

        String target = """
            ["SQL", "Spring", "Java"]
            """;

        JsonDifferenceResponse response = jsonComparisonService.compare(source, target);

        assertFalse(response.identical());
        assertEquals(2, response.differences().size());

        JsonDifference firstDifference = response.differences().get(0);
        JsonDifference secondDifference = response.differences().get(1);

        assertEquals("$[0]", firstDifference.path());
        assertEquals(DifferenceType.MODIFIED, firstDifference.type());
        assertEquals("Java", ((JsonNode) firstDifference.oldValue()).stringValue());
        assertEquals("SQL", ((JsonNode) firstDifference.newValue()).stringValue());

        assertEquals("$[2]", secondDifference.path());
        assertEquals(DifferenceType.MODIFIED, secondDifference.type());
        assertEquals("SQL", ((JsonNode) secondDifference.oldValue()).stringValue());
        assertEquals("Java", ((JsonNode) secondDifference.newValue()).stringValue());
    }
}