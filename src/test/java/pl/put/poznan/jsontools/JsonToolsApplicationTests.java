package pl.put.poznan.jsontools;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import pl.put.poznan.jsontools.service.JsonFilterService;
import pl.put.poznan.jsontools.service.JsonFormatService;

@SpringBootTest
class JsonToolsApplicationTests {

    @Autowired
    private JsonFormatService jsonFormatService;

    @Autowired
    private JsonFilterService jsonFilterService;

    @Test
    void contextLoads() {
        assertThat(jsonFormatService).isNotNull();
        assertThat(jsonFilterService).isNotNull();
    }
}
