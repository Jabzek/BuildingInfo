package pl.put.poznan.buildinginfo.logic;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuildingAreaTest {

    @Test
    void getAreaReturnsSumOfFloorAreas() {
        Room room1 = new Room(1, "Room 1", 42.0, 126.0, 94.5, 210.0);
        Room room2 = new Room(2, "Room 2", 35.0, 98.0, 117.6, 105.0);
        Floor firstFloor = new Floor(110, "Basement", Arrays.asList(room1, room2));

        Room room3 = new Room(3, "Room 3", 85.0, 272.0, 462.4, 595.0);
        Floor secondFloor = new Floor(120, "Ground Floor", Collections.singletonList(room3));

        Building building = new Building(10, "Tech Hub", Arrays.asList(firstFloor, secondFloor));

        assertEquals(162.0, building.getArea());
    }

    @Test
    void getAreaReturnsZeroWhenBuildingHasNoFloors() {
        Building building = new Building(10, "Empty", Collections.emptyList());

        assertEquals(0.0, building.getArea());
    }
}
