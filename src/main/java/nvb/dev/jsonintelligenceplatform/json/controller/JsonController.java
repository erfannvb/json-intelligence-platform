package nvb.dev.jsonintelligenceplatform.json.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import nvb.dev.jsonintelligenceplatform.json.dto.ErrorResponse;
import nvb.dev.jsonintelligenceplatform.json.dto.ValidationResponse;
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

}
