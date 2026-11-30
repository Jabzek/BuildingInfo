package pl.put.poznan.buildinginfo.logic;

public abstract class Location {

    private int id;
    private String name;

    public Location() {
    }

    public Location(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract double getArea();

    public abstract double getCube();

    public abstract double getLightPerArea();

    public abstract double getHeatingPerCube();

    public abstract void accept(LocationVisitor visitor);

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}