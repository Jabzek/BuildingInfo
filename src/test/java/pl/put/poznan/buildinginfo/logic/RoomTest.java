package pl.put.poznan.buildinginfo.logic;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RoomTest {

    @Test
    void getAreaReturnsConfiguredRoomArea() {
        Room room = new Room(1101, "Server Room", 42.0, 126.0, 94.5, 210.0);

        assertEquals(42.0, room.getArea());
    }

    @Test
    void setAreaUpdatesConfiguredRoomArea() {
        Room room = new Room();
        room.setArea(35.5);

        assertEquals(35.5, room.getArea());
    }
}
