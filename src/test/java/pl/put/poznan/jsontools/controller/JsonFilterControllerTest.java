package pl.put.poznan.jsontools.controller;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import pl.put.poznan.jsontools.config.JacksonConfig;
import pl.put.poznan.jsontools.dto.FilterRequest;
import pl.put.poznan.jsontools.exception.GlobalExceptionHandler;
import pl.put.poznan.jsontools.service.JsonFilterService;
import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link JsonFilterController}.
 */
@WebMvcTest(JsonFilterController.class)
@Import({
    BaseJsonTransformer.class,
    JacksonConfig.class,
    GlobalExceptionHandler.class
})
class JsonFilterControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private JsonFilterService jsonFilterService;

    @Test
    void include_returns200WithExpectedPayload() throws Exception {
        JsonNode input = objectMapper.readTree("{\"a\":1,\"b\":2}");
        JsonNode expected = objectMapper.readTree("{\"a\":1}");
        when(jsonFilterService.include(eq(input), eq(Set.of("a")))).thenReturn(expected);

        String body = "{\"data\":{\"a\":1,\"b\":2},\"properties\":[\"a\"]}";

        mockMvc.perform(post("/api/v1/json/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.a").value(1))
                .andExpect(jsonPath("$.b").doesNotExist());
    }

    @Test
    void exclude_returns200WithExpectedPayload() throws Exception {
        JsonNode input = objectMapper.readTree("{\"a\":1,\"b\":2}");
        JsonNode expected = objectMapper.readTree("{\"b\":2}");
        when(jsonFilterService.exclude(eq(input), eq(Set.of("a")))).thenReturn(expected);

        String body = "{\"data\":{\"a\":1,\"b\":2},\"properties\":[\"a\"]}";

        mockMvc.perform(post("/api/v1/json/filter/exclude")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.b").value(2))
                .andExpect(jsonPath("$.a").doesNotExist());
    }

    @Test
    void include_missingData_returns400() throws Exception {
        String body = "{\"properties\":[\"a\"]}";

        mockMvc.perform(post("/api/v1/json/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void include_missingProperties_returns400() throws Exception {
        String body = "{\"data\":{\"a\":1}}";

        mockMvc.perform(post("/api/v1/json/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void include_invalidJsonSyntax_returns400() throws Exception {
        String body = "{invalid json";

        mockMvc.perform(post("/api/v1/json/filter/include")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());
    }

    @Test
    void include_wrongContentType_returns415() throws Exception {
        mockMvc.perform(post("/api/v1/json/filter/include")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"data\":{},\"properties\":[]}"))
                .andExpect(status().isUnsupportedMediaType());
    }
}