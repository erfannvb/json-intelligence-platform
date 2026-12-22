package nvb.dev.jsonintelligenceplatform.json.service;

import com.jayway.jsonpath.InvalidJsonException;
import com.jayway.jsonpath.InvalidPathException;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonQueryRequest;
import nvb.dev.jsonintelligenceplatform.json.dto.JsonQueryResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonQueryServiceTest {

    JsonQueryService jsonQueryService;

    @BeforeEach
    void setUp() {
        jsonQueryService = new JsonQueryService(new ObjectMapper());
    }

    @Test
    void shouldThrowInvalidJsonExceptionWhenJsonIsMalformed() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\"", "$.name");
        assertThrows(InvalidJsonException.class, () -> jsonQueryService.query(request));
    }

    @Test
    void shouldThrowInvalidPathExceptionWhenExpressionIsMalformed() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\"}", "$.[");
        assertThrows(InvalidPathException.class, () -> jsonQueryService.query(request));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenJsonIsBlank() {
        JsonQueryRequest request = new JsonQueryRequest("    ", "$.name");
        assertThrows(IllegalArgumentException.class, () -> jsonQueryService.query(request));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenExpressionIsBlank() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\"}", "  ");
        assertThrows(IllegalArgumentException.class, () -> jsonQueryService.query(request));
    }

    @Test
    void shouldThrowIllegalArgumentExceptionWhenRequestIsNull() {
        assertThrows(IllegalArgumentException.class,
                () -> jsonQueryService.query(null));
    }

    @Test
    void shouldReturnEmptyMatchesWhenExpressionFindsNoResults() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\"}", "$.age");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches()).isEmpty();
        assertThat(response.matchCount()).isZero();
    }

    @Test
    void shouldReturnSingleMatchWhenExpressionFindsOneResult() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\",\"age\":28}", "$.name");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isString()).isTrue();
                    assertThat(node.asString()).isEqualTo("Erfan");
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnMultipleMatchesWhenExpressionFindsMultipleResults() {
        JsonQueryRequest request = new JsonQueryRequest(
                "{\"users\":[{\"name\":\"Alice\"},{\"name\":\"Bob\"},{\"name\":\"Charlie\"}]}",
                "$.users[*].name"
        );

        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(3)
                .allSatisfy(node -> assertThat(node.isString()).isTrue())
                .extracting(JsonNode::asString).containsExactly("Alice", "Bob", "Charlie");
        assertThat(response.matchCount()).isEqualTo(3);
    }

    @Test
    void shouldReturnArrayAsSingleMatchWhenExpressionSelectsArray() {
        JsonQueryRequest request = new JsonQueryRequest(
                "{\"users\":[{\"name\":\"Alice\"},{\"name\":\"Bob\"}]}",
                "$.users"
        );

        JsonQueryResponse response = jsonQueryService.query(request);

        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isArray()).isTrue();
                    assertThat(node.size()).isEqualTo(2);

                    assertThat(node.get(0).get("name").asString()).isEqualTo("Alice");
                    assertThat(node.get(1).get("name").asString()).isEqualTo("Bob");
                });

        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnNullNodeWhenExpressionSelectsNullValue() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\": null}", "$.name");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> assertThat(node.isNull()).isTrue());
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnNumericNodeWhenExpressionSelectsNumber() {
        JsonQueryRequest request = new JsonQueryRequest("{\"age\": 28}", "$.age");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isNumber()).isTrue();
                    assertThat(node.asInt()).isEqualTo(28);
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnBooleanNodeWhenExpressionSelectsBoolean() {
        JsonQueryRequest request = new JsonQueryRequest("{\"active\": true}", "$.active");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isBoolean()).isTrue();
                    assertThat(node.asBoolean()).isTrue();
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnObjectNodeWhenExpressionSelectsObject() {
        JsonQueryRequest request = new JsonQueryRequest("{\"user\":{\"name\":\"Alice\",\"age\":28}}", "$.user");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isObject()).isTrue();
                    assertThat(node.get("name").asString()).isEqualTo("Alice");
                    assertThat(node.get("age").asInt()).isEqualTo(28);
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnRootObjectWhenExpressionSelectsRoot() {
        JsonQueryRequest request = new JsonQueryRequest("{\"name\":\"Erfan\",\"age\":28}", "$");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isObject()).isTrue();
                    assertThat(node.get("name").asString()).isEqualTo("Erfan");
                    assertThat(node.get("age").asInt()).isEqualTo(28);
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnRootArrayWhenExpressionSelectsRoot() {
        JsonQueryRequest request = new JsonQueryRequest("[10,20,30]", "$");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isArray()).isTrue();
                    assertThat(node.asArray()).hasSize(3);

                    assertThat(node.get(0).asInt()).isEqualTo(10);
                    assertThat(node.get(1).asInt()).isEqualTo(20);
                    assertThat(node.get(2).asInt()).isEqualTo(30);
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnNestedPropertyWhenExpressionSelectsNestedProperty() {
        JsonQueryRequest request = new JsonQueryRequest("{\"user\":{\"profile\":{\"city\":\"Berlin\"}}}",
                "$.user.profile.city");
        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(1)
                .first()
                .satisfies(node -> {
                    assertThat(node.isString()).isTrue();
                    assertThat(node.asString()).isEqualTo("Berlin");
                });
        assertThat(response.matchCount()).isEqualTo(1);
    }

    @Test
    void shouldReturnMultipleMatchesFromNestedArrays() {
        JsonQueryRequest request = new JsonQueryRequest(
                "{\"users\":[{\"addresses\":[{\"city\":\"Berlin\"},{\"city\":\"Hamburg\"}]},{\"addresses\":[{\"city\":\"Munich\"}]}]}",
                "$.users[*].addresses[*].city"
        );

        JsonQueryResponse response = jsonQueryService.query(request);
        assertThat(response.matches())
                .hasSize(3)
                .allSatisfy(node -> assertThat(node.isString()).isTrue())
                .extracting(JsonNode::asString).containsExactly("Berlin", "Hamburg", "Munich");
        assertThat(response.matchCount()).isEqualTo(3);
    }

    @Test
    void shouldReturnOnlyMatchingElementsWhenFilterExpressionIsUsed() {
        JsonQueryRequest request = new JsonQueryRequest(
                "{\"users\":[{\"name\":\"Alice\",\"age\":25},{\"name\":\"Bob\",\"age\":16},{\"name\":\"Charlie\",\"age\":30}]}",
                "$.users[?(@.age >= 18)]"
        );

        JsonQueryResponse response = jsonQueryService.query(request);

        assertThat(response.matches())
                .hasSize(2)
                .allSatisfy(node -> assertThat(node.isObject()).isTrue())
                .extracting(node -> node.get("name").asString()).containsExactly("Alice", "Charlie");
        assertThat(response.matchCount()).isEqualTo(2);
    }
}