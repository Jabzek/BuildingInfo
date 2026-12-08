package pl.put.poznan.buildinginfo.rest;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import pl.put.poznan.buildinginfo.app.BuildingInfoApplication;

@SpringBootTest(classes = BuildingInfoApplication.class)
@AutoConfigureMockMvc
class BuildingInfoControllerTest {

    private static final String BUILDING_JSON = "[{\"id\":1,\"name\":\"Building\",\"floors\":["
            + "{\"id\":10,\"name\":\"Floor\",\"rooms\":["
            + "{\"id\":101,\"name\":\"Room\",\"area\":10,\"cube\":20,\"heating\":15,\"light\":30}]}]}]";
    private static final String MULTI_ROOM_BUILDING_JSON = "[{\"id\":1,\"name\":\"Building\",\"floors\":["
            + "{\"id\":10,\"name\":\"Floor\",\"rooms\":["
            + "{\"id\":101,\"name\":\"First\",\"area\":10,\"cube\":20,\"heating\":15,\"light\":30},"
            + "{\"id\":102,\"name\":\"Second\",\"area\":10,\"cube\":30,\"heating\":15,\"light\":30}]},"
            + "{\"id\":20,\"name\":\"Upper Floor\",\"rooms\":["
            + "{\"id\":201,\"name\":\"Third\",\"area\":10,\"cube\":40,\"heating\":15,\"light\":30}]}]}]";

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
    void postCubeReturnsRoomValuesAndAggregatedFloorAndBuildingCubes() throws Exception {
        mockMvc.perform(post("/api/cube")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(MULTI_ROOM_BUILDING_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].value").value(90.0))
                .andExpect(jsonPath("$[0].children[0].value").value(50.0))
                .andExpect(jsonPath("$[0].children[0].children[0].value").value(20.0))
                .andExpect(jsonPath("$[0].children[0].children[1].value").value(30.0))
                .andExpect(jsonPath("$[0].children[1].value").value(40.0));
    }

    @Test
    void getCubeReturnsRoomFloorAndBuildingCubes() throws Exception {
        mockMvc.perform(get("/rooms/{roomId}/cube", 1101))
                .andExpect(status().isOk())
                .andExpect(content().string("126.0"));

        mockMvc.perform(get("/floors/{floorId}/cube", 110))
                .andExpect(status().isOk())
                .andExpect(content().string("224.0"));

        mockMvc.perform(get("/buildings/{buildingId}/cube", 10))
                .andExpect(status().isOk())
                .andExpect(content().string("816.0"));

        mockMvc.perform(get(
                        "/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/cube", 10, 110, 1102))
                .andExpect(status().isOk())
                .andExpect(content().string("98.0"));
    }

    @Test
    void postLightPerAreaReturnsRoomValuesAndAveragedFloorAndBuildingLightPerArea() throws Exception {
        String json = "[{\"id\":1,\"name\":\"Building\",\"floors\":["
                + "{\"id\":10,\"name\":\"Floor 1\",\"rooms\":["
                + "{\"id\":101,\"name\":\"Room 1\",\"area\":10,\"cube\":30,\"heating\":15,\"light\":50},"
                + "{\"id\":102,\"name\":\"Room 2\",\"area\":20,\"cube\":60,\"heating\":30,\"light\":60}]},"
                + "{\"id\":20,\"name\":\"Floor 2\",\"rooms\":["
                + "{\"id\":201,\"name\":\"Room 3\",\"area\":0,\"cube\":30,\"heating\":15,\"light\":80}]}]}]";

        mockMvc.perform(post("/api/light-per-area")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].value").value(2.0))
                .andExpect(jsonPath("$[0].children[0].value").value(4.0))
                .andExpect(jsonPath("$[0].children[0].children[0].value").value(5.0))
                .andExpect(jsonPath("$[0].children[0].children[1].value").value(3.0))
                .andExpect(jsonPath("$[0].children[1].value").value(0.0))
                .andExpect(jsonPath("$[0].children[1].children[0].value").value(0.0));
    }

    @Test
    void getLightPerAreaReturnsRoomFloorAndBuildingValues() throws Exception {
        mockMvc.perform(get("/rooms/{roomId}/light-per-area", 1101))
                .andExpect(status().isOk())
                .andExpect(content().string("5.0"));

        mockMvc.perform(get("/floors/{floorId}/light-per-area", 110))
                .andExpect(status().isOk())
                .andExpect(content().string("4.0"));

        mockMvc.perform(get("/buildings/{buildingId}/light-per-area", 30))
                .andExpect(status().isOk())
                .andExpect(content().string("6.0"));

        mockMvc.perform(get(
                        "/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/light-per-area", 10, 110, 1102))
                .andExpect(status().isOk())
                .andExpect(content().string("3.0"));
    }

    @Test
    void postHeatingLimitReturnsRoomsAboveLimit() throws Exception {
        String requestJson = "{\"limit\":0.5,\"buildings\":" + BUILDING_JSON + "}";

        mockMvc.perform(post("/api/heating-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].id").value(101));
    }

    @Test
    void postHeatingLimitReturnsEmptyListWhenNoRoomExceedsLimit() throws Exception {
        String requestJson = "{\"limit\":1.0,\"buildings\":" + MULTI_ROOM_BUILDING_JSON + "}";

        mockMvc.perform(post("/api/heating-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void postHeatingLimitReturnsPartialRoomsAboveLimit() throws Exception {
        String requestJson = "{\"limit\":0.4,\"buildings\":" + MULTI_ROOM_BUILDING_JSON + "}";

        mockMvc.perform(post("/api/heating-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(101))
                .andExpect(jsonPath("$[0].heatingPerCube").value(0.75))
                .andExpect(jsonPath("$[1].id").value(102))
                .andExpect(jsonPath("$[1].heatingPerCube").value(0.5));
    }

    @Test
    void postHeatingLimitReturnsAllRoomsWhenThresholdIsLow() throws Exception {
        String requestJson = "{\"limit\":0.1,\"buildings\":" + MULTI_ROOM_BUILDING_JSON + "}";

        mockMvc.perform(post("/api/heating-limit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void postRejectsUnknownMetric() throws Exception {
        mockMvc.perform(post("/api/not-a-metric")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BUILDING_JSON))
                .andExpect(status().isBadRequest());
    }
}
