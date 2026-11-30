package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;

public class HeatingLimitVisitor implements LocationVisitor {

    private final double limit;
    private final List<Room> exceedingRooms = new ArrayList<>();

    public HeatingLimitVisitor(double limit) {
        this.limit = limit;
    }

    @Override
    public void visit(Building building) {
        // Wizyta w budynku - przejście dalej realizuje metoda accept() w Building
    }

    @Override
    public void visit(Floor floor) {
        // Wizyta na poziomie - przejście dalej realizuje metoda accept() w Floor
    }

    @Override
    public void visit(Room room) {
        if (room.getHeatingPerCube() > limit) {
            exceedingRooms.add(room);
        }
    }

    public List<Room> getExceedingRooms() {
        return exceedingRooms;
    }
}