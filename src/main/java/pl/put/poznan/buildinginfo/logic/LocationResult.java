package pl.put.poznan.buildinginfo.logic;

import java.util.List;

public class LocationResult {

    private final int id;
    private final String name;
    private final double value;
    private final List<LocationResult> children;

    public LocationResult(int id, String name, double value, List<LocationResult> children) {
        this.id = id;
        this.name = name;
        this.value = value;
        this.children = children;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getValue() {
        return value;
    }

    public List<LocationResult> getChildren() {
        return children;
    }
}
