package nvb.dev.jsonintelligenceplatform.json.controller;

import lombok.RequiredArgsConstructor;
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

    @PostMapping(path = "/validate", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ValidationResponse> validateJson(@RequestBody String rawJson) {
        boolean valid = jsonService.validateJson(rawJson);
        ValidationResponse validationResponse = new ValidationResponse(
                valid,
                valid ? "Valid JSON" : "Invalid JSON"
        );

        return ResponseEntity
                .ok(validationResponse);
    }

    @PostMapping(path = "/format", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> formatJson(@RequestBody String rawJson) {
        return ResponseEntity
                .ok(jsonService.formatJson(rawJson));
    }

    @PostMapping(path = "/minify", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> minifyJson(@RequestBody String rawJson) {
        return ResponseEntity
                .ok(jsonService.minifyJson(rawJson));
    }

}
