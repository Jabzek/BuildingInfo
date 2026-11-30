package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;

public class Building extends Location {

    private List<Floor> floors = new ArrayList<>();

    public Building() {
    }

    public Building(int id, String name, List<Floor> floors) {
        super(id, name);
        this.floors = floors != null ? floors : new ArrayList<>();
    }

    @Override
    public double getArea() {
        return floors.stream()
                .mapToDouble(Location::getArea)
                .sum();
    }

    @Override
    public double getCube() {
        return floors.stream()
                .mapToDouble(Location::getCube)
                .sum();
    }

    @Override
    public double getLightPerArea() {
        return floors.stream()
                .mapToDouble(Location::getLightPerArea)
                .average()
                .orElse(0.0);
    }

    @Override
    public double getHeatingPerCube() {
        return floors.stream()
                .mapToDouble(Location::getHeatingPerCube)
                .average()
                .orElse(0.0);
    }

    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
        for (Floor floor : floors) {
            floor.accept(visitor);
        }
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public void setFloors(List<Floor> floors) {
        this.floors = floors != null ? floors : new ArrayList<>();
    }
}