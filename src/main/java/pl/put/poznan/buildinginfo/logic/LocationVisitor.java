package pl.put.poznan.buildinginfo.logic;

public interface LocationVisitor {
    void visit(Building building);
    void visit(Floor floor);
    void visit(Room room);
}