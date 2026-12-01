package pl.put.poznan.buildinginfo.rest;

import java.util.List;

import pl.put.poznan.buildinginfo.logic.Building;

public class HeatingLimitRequest {

    private Double limit;
    private List<Building> buildings;

    public HeatingLimitRequest() {
    }

    public HeatingLimitRequest(Double limit, List<Building> buildings) {
        this.limit = limit;
        this.buildings = buildings;
    }

    public Double getLimit() {
        return limit;
    }

    public void setLimit(Double limit) {
        this.limit = limit;
    }

    public List<Building> getBuildings() {
        return buildings;
    }

    public void setBuildings(List<Building> buildings) {
        this.buildings = buildings;
    }
}