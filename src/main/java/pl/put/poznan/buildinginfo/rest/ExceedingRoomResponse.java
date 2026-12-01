package pl.put.poznan.buildinginfo.rest;

import pl.put.poznan.buildinginfo.logic.Room;

public class ExceedingRoomResponse {

    private final int id;
    private final String name;
    private final double area;
    private final double cube;
    private final double heating;
    private final double light;
    private final double heatingPerCube;

    public ExceedingRoomResponse(int id, String name, double area, double cube,
                                 double heating, double light, double heatingPerCube) {
        this.id = id;
        this.name = name;
        this.area = area;
        this.cube = cube;
        this.heating = heating;
        this.light = light;
        this.heatingPerCube = heatingPerCube;
    }

    public static ExceedingRoomResponse fromRoom(Room room) {
        return new ExceedingRoomResponse(
                room.getId(),
                room.getName(),
                room.getArea(),
                room.getCube(),
                room.getHeating(),
                room.getLight(),
                room.getHeatingPerCube()
        );
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getArea() {
        return area;
    }

    public double getCube() {
        return cube;
    }

    public double getHeating() {
        return heating;
    }

    public double getLight() {
        return light;
    }

    public double getHeatingPerCube() {
        return heatingPerCube;
    }
}
