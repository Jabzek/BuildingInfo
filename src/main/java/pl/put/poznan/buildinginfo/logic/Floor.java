package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;

public class Floor extends Location {

    private List<Room> rooms = new ArrayList<>();

    public Floor() {
    }

    public Floor(int id, String name, List<Room> rooms) {
        super(id, name);
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }

    @Override
    public double getArea() {
        return rooms.stream()
                .mapToDouble(Location::getArea)
                .sum();
    }

    @Override
    public double getCube() {
        return rooms.stream()
                .mapToDouble(Location::getCube)
                .sum();
    }

    @Override
    public double getLightPerArea() {
        return rooms.stream()
                .mapToDouble(Location::getLightPerArea)
                .average()
                .orElse(0.0);
    }

    @Override
    public double getHeatingPerCube() {
        return rooms.stream()
                .mapToDouble(Location::getHeatingPerCube)
                .average()
                .orElse(0.0);
    }

    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
        for (Room room : rooms) {
            room.accept(visitor);
        }
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public void setRooms(List<Room> rooms) {
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }
}