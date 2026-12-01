package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class HeatingLimitVisitor implements LocationVisitor {

    private final double limit;
    private final List<Room> exceedingRooms = new ArrayList<>();

    public HeatingLimitVisitor(double limit) {
        if (!Double.isFinite(limit)) {
            throw new IllegalArgumentException("Limit musi być liczbą skończoną");
        }
        this.limit = limit;
    }

    @Override
    public void visit(Building building) {
        // Przejście po piętrach realizuje metoda accept() w Building
    }

    @Override
    public void visit(Floor floor) {
        // Przejście po pomieszczeniach realizuje metoda accept() w Floor
    }

    @Override
    public void visit(Room room) {
        if (room != null && room.getHeatingPerCube() > limit) {
            exceedingRooms.add(room);
        }
    }

    public double getLimit() {
        return limit;
    }

    public List<Room> getExceedingRooms() {
        return Collections.unmodifiableList(exceedingRooms);
    }
}