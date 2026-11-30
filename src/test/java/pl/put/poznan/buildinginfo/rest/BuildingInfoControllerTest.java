package pl.put.poznan.buildinginfo.rest;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import pl.put.poznan.buildinginfo.app.BuildingInfoApplication;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = BuildingInfoApplication.class)
@AutoConfigureMockMvc
class BuildingInfoControllerTest {

    private static final String BUILDING_JSON = "[{\"id\":1,\"name\":\"Building\",\"floors\":["
            + "{\"id\":10,\"name\":\"Floor\",\"rooms\":["
            + "{\"id\":101,\"name\":\"Room\",\"area\":10,\"cube\":20,\"heating\":15,\"light\":30}]}]}]";

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({
            "area, 10.0",
            "cube, 20.0",
            "light-per-area, 3.0",
            "heating-per-cube, 0.75"
    })
    void postCalculatesRequestedMetricAndReturnsJsonTree(String metric, double expectedValue) throws Exception {
        mockMvc.perform(post("/api/{operation}", metric)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BUILDING_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].value").value(expectedValue))
                .andExpect(jsonPath("$[0].children[0].children[0].value").value(expectedValue));
    }

    @Test
    void postHeatingLimitReturnsRoomsAboveLimit() throws Exception {
        mockMvc.perform(post("/api/heating-limit")
                        .queryParam("limit", "0.5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BUILDING_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void postRejectsUnknownMetric() throws Exception {
        mockMvc.perform(post("/api/not-a-metric")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BUILDING_JSON))
                .andExpect(status().isBadRequest());
    }
}
