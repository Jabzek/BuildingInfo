package pl.put.poznan.buildinginfo.logic;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class HeatingLimitVisitorTest {

    private BuildingInfo buildingInfo;
    private List<Building> buildings;

    @BeforeEach
    void setUp() {
        buildingInfo = new BuildingInfo();

        // heatingPerCube: 15 / 20 = 0.75
        Room room1 = new Room(101, "Server Room", 10.0, 20.0, 15.0, 30.0);
        // heatingPerCube: 15 / 30 = 0.50
        Room room2 = new Room(102, "Office", 10.0, 30.0, 15.0, 30.0);
        Floor groundFloor = new Floor(10, "Ground Floor", Arrays.asList(room1, room2));

        // heatingPerCube: 15 / 40 = 0.375
        Room room3 = new Room(201, "Conference Room", 10.0, 40.0, 15.0, 30.0);
        Floor firstFloor = new Floor(20, "First Floor", Collections.singletonList(room3));

        Building building = new Building(1, "Main Building", Arrays.asList(groundFloor, firstFloor));
        buildings = Collections.singletonList(building);
    }

    @Test
    void returnsEmptyListWhenNoRoomExceedsLimit() {
        List<Room> result = buildingInfo.findRoomsExceedingHeatingLimit(buildings, 1.0);

        assertTrue(result.isEmpty());
    }

    @Test
    void returnsSubsetOfRoomsStrictlyAboveLimit() {
        // Limit 0.50: tylko room1 (0.75) przekracza; room2 (0.50) jest równy progowi
        List<Room> result = buildingInfo.findRoomsExceedingHeatingLimit(buildings, 0.50);

        assertEquals(1, result.size());
        assertEquals(101, result.get(0).getId());
    }

    @Test
    void returnsAllRoomsWhenAllExceedLimit() {
        List<Room> result = buildingInfo.findRoomsExceedingHeatingLimit(buildings, 0.20);

        assertEquals(3, result.size());
        assertEquals(Arrays.asList(101, 102, 201),
                Arrays.asList(result.get(0).getId(), result.get(1).getId(), result.get(2).getId()));
    }

    @Test
    void returnsEmptyListForBuildingWithoutFloors() {
        Building emptyBuilding = new Building(2, "Empty", Collections.emptyList());

        List<Room> result = buildingInfo.findRoomsExceedingHeatingLimit(
                Collections.singletonList(emptyBuilding), 0.1);

        assertTrue(result.isEmpty());
    }
}
