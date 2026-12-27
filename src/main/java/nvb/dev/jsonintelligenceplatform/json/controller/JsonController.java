package nvb.dev.jsonintelligenceplatform.json.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import nvb.dev.jsonintelligenceplatform.json.dto.*;
import nvb.dev.jsonintelligenceplatform.json.service.JsonComparisonService;
import nvb.dev.jsonintelligenceplatform.json.service.JsonQueryService;
import nvb.dev.jsonintelligenceplatform.json.service.JsonSchemaValidationService;
import nvb.dev.jsonintelligenceplatform.json.service.JsonService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/json")
@RequiredArgsConstructor
public class JsonController {

    private final JsonService jsonService;
    private final JsonComparisonService jsonComparisonService;
    private final JsonQueryService jsonQueryService;
    private final JsonSchemaValidationService jsonSchemaValidationService;

    @Operation(
            summary = "Validate JSON Input",
            description = "Accepts a raw JSON string and checks whether it contains valid JSON syntax."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "A raw JSON document that needs to be validated.",
            content = @Content(schema = @Schema(implementation = String.class), mediaType = "application/json")
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Returns the validation result, indicating whether the provided JSON is valid.",
                            content = @Content(schema = @Schema(implementation = ValidationResponse.class), mediaType = "application/json")
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Returned when the request body is missing or unreadable.",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class), mediaType = "application/json")
                    )
            }
    )
    @PostMapping(path = "/validate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ValidationResponse> validateJson(@RequestBody @NotBlank String rawJson) {
        boolean valid = jsonService.validateJson(rawJson);
        ValidationResponse validationResponse = new ValidationResponse(
                valid,
                valid ? "Valid JSON" : "Invalid JSON"
        );

        return ResponseEntity
                .ok(validationResponse);
    }

    @Operation(
            summary = "Format JSON Input",
            description = "Accepts a raw JSON string, parses it, and returns a properly formatted, human-readable JSON document with indentation and line breaks."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "A valid JSON document that needs to be formatted.",
            content = @Content(mediaType = "application/json")
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Returns the formatted JSON document as plain text.",
                            content = @Content(schema = @Schema(implementation = String.class), mediaType = "text/plain")
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Returned when the provided JSON is invalid or the request body is empty.",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class), mediaType = "application/json")
                    )
            }
    )
    @PostMapping(path = "/format", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> formatJson(@RequestBody @NotBlank String rawJson) {
        return ResponseEntity
                .ok(jsonService.formatJson(rawJson));
    }

    @Operation(
            summary = "Minify JSON Input",
            description = "Accepts a raw JSON string, parses it, and removes unnecessary whitespace and formatting to produce a compact JSON document."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "A valid JSON document that needs to be minified.",
            content = @Content(mediaType = "application/json")
    )
    @ApiResponses(
            value = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Returns the minified JSON document as plain text.",
                            content = @Content(schema = @Schema(implementation = String.class), mediaType = "text/plain")
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Returned when the provided JSON is invalid or the request body is empty.",
                            content = @Content(schema = @Schema(implementation = ErrorResponse.class), mediaType = "application/json")
                    )
            }
    )
    @PostMapping(path = "/minify", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> minifyJson(@RequestBody @NotBlank String rawJson) {
        return ResponseEntity
                .ok(jsonService.minifyJson(rawJson));
    }

    @Operation(
            summary = "Compare two JSON documents",
            description = "Compares two JSON documents and returns their differences, "
                    + "including added, removed, and modified values."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "JSON documents compared successfully",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = JsonDifferenceResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request or invalid JSON documents",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Internal server error",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping(path = "/compare", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JsonDifferenceResponse> compareJson(@RequestBody JsonRequest jsonRequest) {
        JsonDifferenceResponse response =
                jsonComparisonService.compare(jsonRequest.sourceJson(), jsonRequest.targetJson());
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Query JSON using JSONPath",
            description = "Accepts a JSON document and a JSONPath expression, evaluates the expression, and returns all matching values."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "A JSON document and the JSONPath expression used to select values.",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = JsonQueryRequest.class)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "JSONPath query executed successfully.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = JsonQueryResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request, malformed JSON document, or invalid JSONPath expression.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping(path = "/query", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JsonQueryResponse> queryJson(@RequestBody JsonQueryRequest request) {
        JsonQueryResponse response = jsonQueryService.query(request);
        return ResponseEntity.ok(response);
    }

    @Operation(
            summary = "Validate JSON against a JSON Schema",
            description = "Accepts a JSON document and a JSON Schema, validates the document against the schema, " +
                    "and returns whether the document satisfies the schema along with any validation errors."
    )
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "A JSON document and the JSON Schema used to validate it.",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = @Schema(implementation = JsonSchemaValidationRequest.class)
            )
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Validation completed successfully. The response indicates whether the JSON document satisfies the schema.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = JsonSchemaValidationResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Invalid request, malformed JSON document, malformed JSON Schema, or missing required fields.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "500",
                    description = "Unexpected internal server error.",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping(path = "/schema/validate", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JsonSchemaValidationResponse> validateSchema(@Valid @RequestBody JsonSchemaValidationRequest request) {
        JsonSchemaValidationResponse response = jsonSchemaValidationService.validateSchema(request);
        return ResponseEntity.ok(response);
    }

}
