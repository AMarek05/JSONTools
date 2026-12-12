package pl.put.poznan.jsontools;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import pl.put.poznan.jsontools.service.JsonFilterService;
import pl.put.poznan.jsontools.service.JsonFormatService;

@SpringBootTest
@AutoConfigureMockMvc
class JsonToolsApplicationTests {

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JsonFormatService jsonFormatService;

    @Autowired
    private JsonFilterService jsonFilterService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void contextLoads() {
        assertThat(objectMapper).isNotNull();
        assertThat(jsonFormatService).isNotNull();
        assertThat(jsonFilterService).isNotNull();
    }

    @Test
    void openApiDocsExposesApplicationMetadataAndHealthEndpoint() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.info.title").value("JSONTools REST API"))
                .andExpect(jsonPath("$.paths['/api/v1/health'].get").exists())
                .andReturn();

        String apiDocsJson = result.getResponse().getContentAsString();
        assertThat(apiDocsJson).doesNotContain("/api/v1/test");

        Path openApiOutput = Path.of("target", "reports", "openapi.json");
        Files.createDirectories(openApiOutput.getParent());
        Files.writeString(openApiOutput, apiDocsJson, StandardCharsets.UTF_8);
    }

    @Test
    void swaggerUiIndexHtmlRendersSuccessfully() throws Exception {
        mockMvc.perform(get("/swagger-ui/index.html"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_HTML))
                .andExpect(content().string(containsString("swagger-ui")));
    }
}
