package pl.put.poznan.jsontools.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.jsontools.config.JacksonConfig;
import pl.put.poznan.jsontools.exception.GlobalExceptionHandler;
import pl.put.poznan.jsontools.service.JsonFormatService;
import pl.put.poznan.jsontools.transformer.BaseJsonTransformer;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JsonFormatController.class)
@Import({JsonFormatService.class, BaseJsonTransformer.class, JacksonConfig.class, GlobalExceptionHandler.class})
class JsonFormatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void minify_returns200AndSingleLineJsonWithoutNewlines() throws Exception {
        String payload = """
                {
                  "name": "test",
                  "items": [1, 2, 3]
                }
                """;

        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(not(containsString("\n"))))
                .andExpect(content().string(not(containsString("\r"))))
                .andExpect(content().string("{\"name\":\"test\",\"items\":[1,2,3]}"));
    }

    @Test
    void prettify_returns200AndIndentedJson() throws Exception {
        String payload = "{\"name\":\"test\",\"active\":true}";

        mockMvc.perform(post("/api/v1/json/prettify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(content().string(containsString("\n")))
                .andExpect(content().string(containsString("  ")));
    }

    @Test
    void endpoints_return400OnInvalidJson() throws Exception {
        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/v1/json/prettify")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(""))
                .andExpect(status().isBadRequest());
    }

    @Test
    void endpoints_return415OnWrongContentType() throws Exception {
        mockMvc.perform(post("/api/v1/json/minify")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"a\":1}"))
                .andExpect(status().isUnsupportedMediaType());

        mockMvc.perform(post("/api/v1/json/prettify")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{\"a\":1}"))
                .andExpect(status().isUnsupportedMediaType());
    }
}