package pl.put.poznan.buildinginfo.rest;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import javax.annotation.PostConstruct;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.fasterxml.jackson.databind.ObjectMapper;

import pl.put.poznan.buildinginfo.logic.Building;
import pl.put.poznan.buildinginfo.logic.BuildingInfo;
import pl.put.poznan.buildinginfo.logic.Floor;
import pl.put.poznan.buildinginfo.logic.LocationResult;
import pl.put.poznan.buildinginfo.logic.Room;

@RestController
public class BuildingInfoController {

    private static final Logger logger = LoggerFactory.getLogger(BuildingInfoController.class);
    private final ObjectMapper objectMapper;
    private final BuildingInfo buildingInfo;
    private final List<Building> buildings = new ArrayList<>();

    public BuildingInfoController(ObjectMapper objectMapper, BuildingInfo buildingInfo) {
        this.objectMapper = objectMapper;
        this.buildingInfo = buildingInfo;
    }

    @PostConstruct
    public void loadBuildingData() {
        logger.info("Wczytywanie danych budynków z pliku data.json");
        try (java.io.InputStream data = new ClassPathResource("data.json").getInputStream()) {
            Building[] loadedBuildings = objectMapper.readValue(data, Building[].class);
            buildings.clear();
            if (loadedBuildings != null) {
                buildings.addAll(Arrays.asList(loadedBuildings));
            }
            logger.debug("Wczytano {} budynków z data.json", buildings.size());
        } catch (IOException exception) {
            throw new IllegalStateException("Nie można wczytać danych budynków z data.json", exception);
        }
    }

    /**
     * Deserializuje hierarchię budynków z JSON-a, wykonuje wskazaną miarę
     * na każdym poziomie lokalizacji i zwraca wynik jako JSON.
     *
     * @param operation jedna z miar: area, cube, light-per-area, heating-per-cube
     * @param input lista budynków wraz z piętrami i pomieszczeniami
     * @return drzewo lokalizacji z wyliczoną wartością w polu value
     */
    @PostMapping(value = "/api/{operation}", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<LocationResult> calculate(@PathVariable String operation,
                                          @RequestBody List<Building> input) {
        logger.info("Otrzymano żądanie POST /api/{}", operation);
        validateBuildings(input);
        BuildingInfo.Metric metric = BuildingInfo.Metric.fromPath(operation)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Nieznana funkcja. Dostępne: area, cube, light-per-area, heating-per-cube"
                ));
        logger.debug("Przetwarzanie operacji '{}' dla {} budynków", operation, input.size());
        return buildingInfo.calculate(input, metric);
    }

    /**
     * Deserializuje żądanie zawierające wartość graniczną oraz listę budynków z JSON-a
     * i zwraca obiekty reprezentujące pomieszczenia przekraczające wskazany limit ogrzewania na m³.
     *
     * @param request obiekt wejściowy z wartością graniczną (limit) oraz listą budynków
     * @return lista obiektów reprezentujących pomieszczenia przekraczające limit w formacie JSON
     */
    @PostMapping(value = "/api/heating-limit", consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public List<ExceedingRoomResponse> findRoomsExceedingHeatingLimit(@RequestBody HeatingLimitRequest request) {
        logger.info("Otrzymano żądanie POST /api/heating-limit");
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brak danych wejściowych");
        }
        if (request.getLimit() == null || !Double.isFinite(request.getLimit())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Limit musi być liczbą skończoną");
        }
        validateBuildings(request.getBuildings());
        logger.debug("Wyszukiwanie pomieszczeń przekraczających limit ogrzewania: {} (liczba budynków: {})",
                request.getLimit(), request.getBuildings().size());
        List<ExceedingRoomResponse> result = buildingInfo
                .findRoomsExceedingHeatingLimit(request.getBuildings(), request.getLimit())
                .stream()
                .map(ExceedingRoomResponse::fromRoom)
                .collect(Collectors.toList());
        logger.info("Zwracanie {} pomieszczeń przekraczających limit {}", result.size(), request.getLimit());
        return result;
    }

    private void validateBuildings(List<Building> input) {
        if (input == null || input.stream().anyMatch(Objects::isNull)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wejście musi być listą budynków");
        }
        for (Building building : input) {
            if (building.getFloors().stream().anyMatch(Objects::isNull)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Budynek zawiera nieprawidłowe piętro");
            }
            for (Floor floor : building.getFloors()) {
                if (floor.getRooms().stream().anyMatch(Objects::isNull)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Piętro zawiera nieprawidłowe pomieszczenie");
                }
            }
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
     * Zwraca kubaturę pomieszczenia o podanym identyfikatorze.
     * Pomieszczenie jest wyszukiwane we wszystkich piętrach i budynkach.
     *
     * @param roomId identyfikator pomieszczenia
     * @return kubatura pomieszczenia w metrach sześciennych
     */
    @GetMapping({"/rooms/{roomId}/cube", "/room/{roomId}/cube"})
    public double getRoomCube(@PathVariable int roomId) {
        return findRoom(roomId).getCube();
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
     * Zwraca moc oświetlenia w przeliczeniu na m² dla pomieszczenia.
     *
     * @param roomId identyfikator pomieszczenia
     * @return moc oświetlenia na m²; 0, gdy powierzchnia pomieszczenia nie jest dodatnia
     */
    @GetMapping({"/rooms/{roomId}/light-per-area", "/room/{roomId}/light-per-area"})
    public double getRoomLightPerArea(@PathVariable int roomId) {
        return findRoom(roomId).getLightPerArea();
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
     * Zwraca łączną kubaturę piętra jako sumę kubatur jego pomieszczeń.
     *
     * @param floorId identyfikator piętra
     * @return łączna kubatura piętra w metrach sześciennych
     */
    @GetMapping({"/floors/{floorId}/cube", "/floor/{floorId}/cube"})
    public double getFloorCube(@PathVariable int floorId) {
        for (Building building : buildings) {
            for (Floor floor : building.getFloors()) {
                if (floor.getId() == floorId) {
                    return floor.getCube();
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
     * Zwraca średnią moc oświetlenia na m² w pomieszczeniach piętra.
     *
     * @param floorId identyfikator piętra
     * @return średnia moc oświetlenia na m²; 0 dla piętra bez pomieszczeń
     */
    @GetMapping({"/floors/{floorId}/light-per-area", "/floor/{floorId}/light-per-area"})
    public double getFloorLightPerArea(@PathVariable int floorId) {
        for (Building building : buildings) {
            for (Floor floor : building.getFloors()) {
                if (floor.getId() == floorId) {
                    return floor.getLightPerArea();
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
     * Zwraca łączną kubaturę budynku jako sumę kubatur jego pięter.
     *
     * @param buildingId identyfikator budynku
     * @return łączna kubatura budynku w metrach sześciennych
     */
    @GetMapping({"/buildings/{buildingId}/cube", "/building/{buildingId}/cube"})
    public double getBuildingCube(@PathVariable int buildingId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));
        return building.getCube();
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
     * Zwraca średnią moc oświetlenia na m² na piętrach budynku.
     *
     * @param buildingId identyfikator budynku
     * @return średnia moc oświetlenia na m²; 0 dla budynku bez pięter
     */
    @GetMapping({"/buildings/{buildingId}/light-per-area", "/building/{buildingId}/light-per-area"})
    public double getBuildingLightPerArea(@PathVariable int buildingId) {
        Building building = buildings.stream()
                .filter(item -> item.getId() == buildingId)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Nie znaleziono budynku"));
        return building.getLightPerArea();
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
     * Zwraca kubaturę pomieszczenia wskazanego przez identyfikatory budynku,
     * piętra i pomieszczenia.
     *
     * @param buildingId identyfikator budynku
     * @param floorId identyfikator piętra
     * @param roomId identyfikator pomieszczenia
     * @return kubatura pomieszczenia w metrach sześciennych
     */
    @GetMapping("/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/cube")
    public double getRoomCube(@PathVariable int buildingId,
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

        return room.getCube();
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

    /**
     * Zwraca moc oświetlenia na m² dla pomieszczenia wskazanego przez hierarchię.
     *
     * @param buildingId identyfikator budynku
     * @param floorId identyfikator piętra
     * @param roomId identyfikator pomieszczenia
     * @return moc oświetlenia na m²; 0, gdy powierzchnia pomieszczenia nie jest dodatnia
     */
    @GetMapping("/buildings/{buildingId}/floors/{floorId}/rooms/{roomId}/light-per-area")
    public double getRoomLightPerArea(@PathVariable int buildingId,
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

        return room.getLightPerArea();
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
