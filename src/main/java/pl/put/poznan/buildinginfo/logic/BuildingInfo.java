package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class BuildingInfo {

    private static final Logger logger = LoggerFactory.getLogger(BuildingInfo.class);

    public List<LocationResult> calculate(List<Building> buildings, Metric metric) {
        logger.info("Rozpoczęto obliczanie miary {} dla {} budynków", metric, buildings.size());
        List<LocationResult> results = new ArrayList<>();
        for (Building building : buildings) {
            logger.debug("Obliczanie miary {} dla budynku id={}, name='{}'",
                    metric, building.getId(), building.getName());
            results.add(toResult(building, metric));
        }
        return results;
    }

    public List<Room> findRoomsExceedingHeatingLimit(List<Building> buildings, double limit) {
        if (buildings == null) {
            throw new IllegalArgumentException("Lista budynków nie może być pusta (null)");
        }
        logger.info("Rozpoczęto przeszukiwanie {} budynków pod kątem przekroczenia limitu ogrzewania: {}",
                buildings.size(), limit);
        HeatingLimitVisitor visitor = new HeatingLimitVisitor(limit);
        for (Building building : buildings) {
            if (building != null) {
                building.accept(visitor);
            }
        }
        List<Room> exceedingRooms = visitor.getExceedingRooms();
        logger.info("Zakończono przeszukiwanie: znaleziono {} pomieszczeń przekraczających limit {}",
                exceedingRooms.size(), limit);
        return exceedingRooms;
    }

    private LocationResult toResult(Building building, Metric metric) {
        List<LocationResult> floors = building.getFloors().stream()
                .map(floor -> toResult(floor, metric))
                .collect(Collectors.toList());
        return new LocationResult(building.getId(), building.getName(), metric.valueOf(building), floors);
    }

    private LocationResult toResult(Floor floor, Metric metric) {
        List<LocationResult> rooms = floor.getRooms().stream()
                .map(room -> new LocationResult(
                        room.getId(),
                        room.getName(),
                        metric.valueOf(room),
                        new ArrayList<>()
                ))
                .collect(Collectors.toList());
        return new LocationResult(floor.getId(), floor.getName(), metric.valueOf(floor), rooms);
    }

    public enum Metric {
        AREA("area", Location::getArea),
        CUBE("cube", Location::getCube),
        LIGHT_PER_AREA("light-per-area", Location::getLightPerArea),
        HEATING_PER_CUBE("heating-per-cube", Location::getHeatingPerCube);

        private final String path;
        private final ToDoubleFunction<Location> calculation;

        Metric(String path, ToDoubleFunction<Location> calculation) {
            this.path = path;
            this.calculation = calculation;
        }

        public double valueOf(Location location) {
            return calculation.applyAsDouble(location);
        }

        public static Optional<Metric> fromPath(String path) {
            for (Metric metric : values()) {
                if (metric.path.equals(path)) {
                    return Optional.of(metric);
                }
            }
            return Optional.empty();
        }
    }
}