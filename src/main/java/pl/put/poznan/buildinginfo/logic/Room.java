package pl.put.poznan.buildinginfo.logic;

public class Room extends Location {

    private double area;
    private double cube;
    private double heating;
    private double light;

    public Room() {
    }

    public Room(int id, String name, double area, double cube, double heating, double light) {
        super(id, name);
        this.area = area;
        this.cube = cube;
        this.heating = heating;
        this.light = light;
    }

    @Override
    public double getArea() {
        return area;
    }

    @Override
    public double getCube() {
        return cube;
    }

    @Override
    public double getLightPerArea() {
        return area > 0 ? light / area : 0.0;
    }

    @Override
    public double getHeatingPerCube() {
        return cube > 0 ? heating / cube : 0.0;
    }

    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
    }

    public void setArea(double area) {
        this.area = area;
    }

    public void setCube(double cube) {
        this.cube = cube;
    }

    public double getHeating() {
        return heating;
    }

    public void setHeating(double heating) {
        this.heating = heating;
    }

    public double getLight() {
        return light;
    }

    public void setLight(double light) {
        this.light = light;
    }
}