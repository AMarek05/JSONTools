package pl.put.poznan.jsontools.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.put.poznan.jsontools.config.JacksonConfig;
import pl.put.poznan.jsontools.config.WebConfig;
import pl.put.poznan.jsontools.dto.FilterRequest;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestErrorController.class)
@Import({
        GlobalExceptionHandler.class,
        WebConfig.class,
        JacksonConfig.class,
        GlobalExceptionHandlerTest.TestErrorController.class
})
class GlobalExceptionHandlerTest {

    private static final String ISO_8601_INSTANT_REGEX =
            "^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z$";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returns415UnsupportedMediaTypeWhenContentTypeIsNotApplicationJson() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/test/json-only")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"a\":1}"))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(415))
                .andExpect(jsonPath("$.error").value("Unsupported Media Type"))
                .andExpect(jsonPath("$.message").value(containsString("application/json")))
                .andExpect(jsonPath("$.path").value("/api/v1/test/json-only"))
                .andReturn();

        assertNoStackTraceLeaked(result.getResponse().getContentAsString());
    }

    @Test
    void returns400BadRequestOnInvalidJsonException() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/test/invalid-json")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Input JSON must not be blank"))
                .andExpect(jsonPath("$.path").value("/api/v1/test/invalid-json"))
                .andReturn();

        assertNoStackTraceLeaked(result.getResponse().getContentAsString());
    }

    @Test
    void returns400BadRequestOnJsonProcessingException() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/test/parse-raw")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("Invalid JSON input")))
                .andExpect(jsonPath("$.path").value("/api/v1/test/parse-raw"))
                .andReturn();

        assertNoStackTraceLeaked(result.getResponse().getContentAsString());
    }

    @Test
    void returns400BadRequestOnHttpMessageNotReadableException() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/test/json-only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"data\": [broken"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("Invalid JSON input")))
                .andExpect(jsonPath("$.path").value("/api/v1/test/json-only"))
                .andReturn();

        assertNoStackTraceLeaked(result.getResponse().getContentAsString());
    }

    @Test
    void returns400BadRequestOnMethodArgumentNotValidException() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/test/json-only")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value(containsString("data")))
                .andExpect(jsonPath("$.message").value(containsString("properties")))
                .andExpect(jsonPath("$.path").value("/api/v1/test/json-only"))
                .andReturn();

        assertNoStackTraceLeaked(result.getResponse().getContentAsString());
    }

    @Test
    void returns500InternalServerErrorWithoutStackTraceOrInternalDetails() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/test/unexpected-error")
                        .header(HttpHeaders.ORIGIN, "http://localhost:3000"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:3000"))
                .andExpect(jsonPath("$.timestamp").value(matchesPattern(ISO_8601_INSTANT_REGEX)))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.error").value("Internal Server Error"))
                .andExpect(jsonPath("$.message").value("An unexpected internal server error occurred"))
                .andExpect(jsonPath("$.path").value("/api/v1/test/unexpected-error"))
                .andReturn();

        String body = result.getResponse().getContentAsString();
        assertNoStackTraceLeaked(body);
        assertThat(body).doesNotContain("secret-internal-failure");
    }

    private void assertNoStackTraceLeaked(String responseBody) {
        assertThat(responseBody)
                .doesNotContain("at pl.put.")
                .doesNotContain("java.lang.")
                .doesNotContain("\"trace\"")
                .doesNotContain("Exception:");
    }

    @TestConfiguration
    @RestController
    @RequestMapping("/api/v1/test")
    static class TestErrorController {

        private final ObjectMapper objectMapper;

        TestErrorController(ObjectMapper objectMapper) {
            this.objectMapper = objectMapper;
        }

        @PostMapping(
                value = "/json-only",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE
        )
        public String jsonOnly(@Valid @RequestBody FilterRequest request) {
            return "{\"ok\":true}";
        }

        @PostMapping(
                value = "/invalid-json",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE
        )
        public String invalidJson(@RequestBody(required = false) String rawJson) {
            throw new InvalidJsonException("Input JSON must not be blank");
        }

        @PostMapping(
                value = "/parse-raw",
                consumes = MediaType.APPLICATION_JSON_VALUE,
                produces = MediaType.APPLICATION_JSON_VALUE
        )
        public String parseRaw(@RequestBody String rawJson) throws JsonProcessingException {
            objectMapper.readTree(rawJson);
            return "{\"ok\":true}";
        }

        @GetMapping(value = "/unexpected-error", produces = MediaType.APPLICATION_JSON_VALUE)
        public String unexpectedError() {
            throw new IllegalStateException("secret-internal-failure");
        }
    }
}
