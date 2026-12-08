package pl.put.poznan.buildinginfo.logic;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FloorAreaTest {

    @Test
    void getAreaReturnsSumOfRoomAreas() {
        Room first = new Room(1, "First", 42.0, 126.0, 94.5, 210.0);
        Room second = new Room(2, "Second", 35.0, 98.0, 117.6, 105.0);
        Floor floor = new Floor(110, "Basement", Arrays.asList(first, second));

        assertEquals(77.0, floor.getArea());
    }

    @Test
    void getAreaReturnsZeroWhenFloorHasNoRooms() {
        Floor floor = new Floor(110, "Empty", Collections.emptyList());

        assertEquals(0.0, floor.getArea());
    }

    @Test
    void getCubeReturnsSumOfRoomCubes() {
        Room first = new Room(1, "First", 42.0, 126.0, 94.5, 210.0);
        Room second = new Room(2, "Second", 35.0, 98.0, 117.6, 105.0);
        Floor floor = new Floor(110, "Basement", Arrays.asList(first, second));

        assertEquals(224.0, floor.getCube());
    }

    @Test
    void getCubeReturnsZeroWhenFloorHasNoRooms() {
        Floor floor = new Floor(110, "Empty", Collections.emptyList());

        assertEquals(0.0, floor.getCube());
    }

    @Test
    void getHeatingPerCubeReturnsAverageRoomConsumptionPerCubicMeter() {
        Room first = new Room(1, "First", 10.0, 10.0, 5.0, 20.0);
        Room second = new Room(2, "Second", 10.0, 20.0, 20.0, 20.0);
        Floor floor = new Floor(110, "Floor", Arrays.asList(first, second));

        assertEquals(0.75, floor.getHeatingPerCube());
    }

    @Test
    void getHeatingPerCubeReturnsZeroWhenFloorHasNoRooms() {
        Floor floor = new Floor(110, "Empty", Collections.emptyList());

        assertEquals(0.0, floor.getHeatingPerCube());
    }

    @Test
    void getLightPerAreaReturnsAverageRoomLightPowerPerSquareMeter() {
        Room first = new Room(1, "First", 10.0, 30.0, 15.0, 50.0);
        Room second = new Room(2, "Second", 20.0, 60.0, 30.0, 60.0);
        Floor floor = new Floor(110, "Floor", Arrays.asList(first, second));

        assertEquals(4.0, floor.getLightPerArea());
    }

    @Test
    void getLightPerAreaReturnsZeroWhenFloorHasNoRooms() {
        Floor floor = new Floor(110, "Empty", Collections.emptyList());

        assertEquals(0.0, floor.getLightPerArea());
    }

    @Test
    void getLightPerAreaHandlesRoomWithZeroArea() {
        Room first = new Room(1, "First", 10.0, 30.0, 15.0, 40.0);
        Room second = new Room(2, "Zero Area", 0.0, 0.0, 0.0, 100.0);
        Floor floor = new Floor(110, "Floor", Arrays.asList(first, second));

        assertEquals(2.0, floor.getLightPerArea());
    }
}
