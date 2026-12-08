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

    @Test
    void getCubeReturnsConfiguredRoomCube() {
        Room room = new Room(1101, "Server Room", 42.0, 126.0, 94.5, 210.0);

        assertEquals(126.0, room.getCube());
    }

    @Test
    void setCubeUpdatesConfiguredRoomCube() {
        Room room = new Room();
        room.setCube(105.5);

        assertEquals(105.5, room.getCube());
    }

    @Test
    void getHeatingPerCubeReturnsHeatingConsumptionPerCubicMeter() {
        Room room = new Room(1101, "Server Room", 42.0, 126.0, 94.5, 210.0);

        assertEquals(0.75, room.getHeatingPerCube());
    }

    @Test
    void getHeatingPerCubeReturnsZeroWhenCubeIsZero() {
        Room room = new Room(1101, "Server Room", 42.0, 0.0, 94.5, 210.0);

        assertEquals(0.0, room.getHeatingPerCube());
    }

    @Test
    void getLightPerAreaReturnsLightPowerPerSquareMeter() {
        Room room = new Room(1101, "Server Room", 42.0, 126.0, 94.5, 210.0);

        assertEquals(5.0, room.getLightPerArea());
    }

    @Test
    void getLightPerAreaReturnsZeroWhenAreaIsZero() {
        Room room = new Room(1101, "Server Room", 0.0, 126.0, 94.5, 210.0);

        assertEquals(0.0, room.getLightPerArea());
    }

    @Test
    void getLightPerAreaReturnsZeroWhenAreaIsNegative() {
        Room room = new Room(1101, "Server Room", -10.0, 126.0, 94.5, 210.0);

        assertEquals(0.0, room.getLightPerArea());
    }
}
