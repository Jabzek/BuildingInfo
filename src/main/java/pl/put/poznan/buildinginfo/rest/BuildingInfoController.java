package pl.put.poznan.buildinginfo.rest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import com.fasterxml.jackson.databind.ObjectMapper;
import pl.put.poznan.buildinginfo.logic.BuildingInfo;
import pl.put.poznan.buildinginfo.logic.Building;
import pl.put.poznan.buildinginfo.logic.Floor;
import pl.put.poznan.buildinginfo.logic.Room;
import java.io.IOException;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.PostConstruct;


@RestController
public class BuildingInfoController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingInfoController.class);
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final List<Building> buildings = new ArrayList<>();

    @PostConstruct
    public void loadBuildingData() {
        try {
            Building[] loadedBuildings = objectMapper.readValue(
                    new ClassPathResource("data.json").getInputStream(),
                    Building[].class
            );
            buildings.clear();
            if (loadedBuildings != null) {
                buildings.addAll(Arrays.asList(loadedBuildings));
            }
        } catch (IOException exception) {
            throw new IllegalStateException("Nie można wczytać danych budynków z data.json", exception);
        }
    }

    /**
     * Zwraca powierzchnię pomieszczenia o podanym identyfikatorze.
     * Pomieszczenie jest wyszukiwane we wszystkich piętrach i budynkach.
     *
     * @param roomId identyfikator pomieszczenia
     * @return powierzchnia pomieszczenia w metrach kwadratowych
     */
    @GetMapping("/rooms/{roomId}/area")
    public double getRoomArea(@PathVariable int roomId) {
        return findRoom(roomId).getArea();
    }

    /**
     * Zwraca zużycie energii na ogrzewanie w przeliczeniu na m³ dla pomieszczenia.
     *
     * @param roomId identyfikator pomieszczenia
     * @return zużycie energii na m³; 0, gdy kubatura pomieszczenia nie jest dodatnia
     */
    @GetMapping({"/rooms/{roomId}/heating-per-cube", "/room/{roomId}/heating-per-cube"})
    public double getRoomHeatingPerCube(@PathVariable int roomId) {
        return findRoom(roomId).getHeatingPerCube();
    }

    /**
     * Zwraca powierzchnię pojedynczego pomieszczenia.
     * Alternatywna forma ścieżki dla zapytania /rooms/{roomId}/area.
     *
     * @param roomId identyfikator pomieszczenia
     * @return powierzchnia pomieszczenia w metrach kwadratowych
     */
    @GetMapping("/room/{roomId}/area")
    public double getSingleRoomArea(@PathVariable int roomId) {
        return getRoomArea(roomId);
    }

    /**
     * Zwraca łączną powierzchnię piętra jako sumę powierzchni jego pomieszczeń.
     *
     * @param floorId identyfikator piętra
     * @return łączna powierzchnia piętra w metrach kwadratowych
     */
    @GetMapping("/floors/{floorId}/area")
    public double getFloorArea(@PathVariable int floorId) {
        for (Building building : buildings) {
            for (Floor floor : building.getFloors()) {
                if (floor.getId() == floorId) {
                    return floor.getArea();
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono piętra");
    }

    /**
     * Zwraca średnią wartość zużycia energii na m³ w pomieszczeniach piętra.
     *
     * @param floorId identyfikator piętra
     * @return średnie zużycie energii na m³; 0 dla piętra bez pomieszczeń
     */
    @GetMapping({"/floors/{floorId}/heating-per-cube", "/floor/{floorId}/heating-per-cube"})
    public double getFloorHeatingPerCube(@PathVariable int floorId) {
        for (Building building : buildings) {
            for (Floor floor : building.getFloors()) {
                if (floor.getId() == floorId) {
                    return floor.getHeatingPerCube();
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono piętra");
    }

    /**
     * Zwraca łączną powierzchnię pojedynczego piętra.
     * Alternatywna forma ścieżki dla zapytania /floors/{floorId}/area.
     *
     * @param floorId identyfikator piętra
     * @return łączna powierzchnia piętra w metrach kwadratowych
     */
    @GetMapping("/floor/{floorId}/area")
    public double getSingleFloorArea(@PathVariable int floorId) {
        return getFloorArea(floorId);
    }

    /**
     * Zwraca łączną powierzchnię budynku jako sumę powierzchni jego pięter.
     *
     * @param buildingId identyfikator budynku
     * @return łączna powierzchnia budynku w metrach kwadratowych
     */
    @GetMapping("/buildings/{buildingId}/area")
    public double getBuildingArea(@PathVariable int buildingId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));
        return building.getArea();
    }

    /**
     * Zwraca średnią wartość zużycia energii na m³ na piętrach budynku.
     *
     * @param buildingId identyfikator budynku
     * @return średnie zużycie energii na m³; 0 dla budynku bez pięter
     */
    @GetMapping({"/buildings/{buildingId}/heating-per-cube", "/building/{buildingId}/heating-per-cube"})
    public double getBuildingHeatingPerCube(@PathVariable int buildingId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));
        return building.getHeatingPerCube();
    }

    /**
     * Zwraca łączną powierzchnię pojedynczego budynku.
     * Alternatywna forma ścieżki dla zapytania /buildings/{buildingId}/area.
     *
     * @param buildingId identyfikator budynku
     * @return łączna powierzchnia budynku w metrach kwadratowych
     */
    @GetMapping("/building/{buildingId}/area")
    public double getSingleBuildingArea(@PathVariable int buildingId) {
        return getBuildingArea(buildingId);
    }

    /**
     * Zwraca powierzchnię pomieszczenia wskazanego przez identyfikatory budynku,
     * piętra i pomieszczenia. Przeglądane obiekty są wyszukiwane według pełnej
     * ścieżki hierarchii.
     *
     * @param buildingId identyfikator budynku
     * @param floorId identyfikator piętra
     * @param roomId identyfikator pomieszczenia
     * @return powierzchnia pomieszczenia w metrach kwadratowych
     */
    @GetMapping("/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/area")
    public double getRoomArea(@PathVariable int buildingId,
                              @PathVariable int floorId,
                              @PathVariable int roomId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));

        Floor floor = building.getFloors().stream()
                .filter(item -> item.getId() == floorId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono piętra"));

        Room room = floor.getRooms().stream()
                .filter(item -> item.getId() == roomId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono pomieszczenia"));

        return room.getArea();
    }

    /**
     * Zwraca zużycie energii na m³ dla pomieszczenia wskazanego przez hierarchię.
     *
     * @param buildingId identyfikator budynku
     * @param floorId identyfikator piętra
     * @param roomId identyfikator pomieszczenia
     * @return zużycie energii na m³; 0, gdy kubatura pomieszczenia nie jest dodatnia
     */
    @GetMapping("/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/heating-per-cube")
    public double getRoomHeatingPerCube(@PathVariable int buildingId,
                                        @PathVariable int floorId,
                                        @PathVariable int roomId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));

        Floor floor = building.getFloors().stream()
                .filter(item -> item.getId() == floorId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono piętra"));

        Room room = floor.getRooms().stream()
                .filter(item -> item.getId() == roomId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono pomieszczenia"));

        return room.getHeatingPerCube();
    }

    private Room findRoom(int roomId) {
        for (Building building : buildings) {
            for (Floor floor : building.getFloors()) {
                for (Room room : floor.getRooms()) {
                    if (room.getId() == roomId) {
                        return room;
                    }
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono pomieszczenia");
    }


}
