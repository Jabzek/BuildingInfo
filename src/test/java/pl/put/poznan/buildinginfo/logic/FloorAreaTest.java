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
}
