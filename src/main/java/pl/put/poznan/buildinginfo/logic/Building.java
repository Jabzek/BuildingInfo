package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca budynek (korzeń hierarchii we wzorcu Kompozyt),
 * agregująca listę należących do niego pięter ({@link Floor}).
 */
public class Building extends Location {

    private List<Floor> floors = new ArrayList<>();

    /**
     * Tworzy pusty obiekt budynku.
     */
    public Building() {
    }

    /**
     * Tworzy budynek o podanym identyfikatorze, nazwie i liście pięter.
     *
     * @param id     unikalny identyfikator budynku
     * @param name   nazwa budynku
     * @param floors lista pięter; w przypadku {@code null} inicjalizowana jako pusta lista
     */
    public Building(int id, String name, List<Floor> floors) {
        super(id, name);
        this.floors = floors != null ? floors : new ArrayList<>();
    }

    /**
     * Zwraca sumaryczną powierzchnię wszystkich pięter w budynku.
     *
     * @return łączna powierzchnia w m²
     */
    @Override
    public double getArea() {
        return floors.stream()
                .mapToDouble(Location::getArea)
                .sum();
    }

    /**
     * Zwraca sumaryczną kubaturę wszystkich pięter w budynku.
     *
     * @return łączna kubatura w m³
     */
    @Override
    public double getCube() {
        return floors.stream()
                .mapToDouble(Location::getCube)
                .sum();
    }

    /**
     * Oblicza średnią moc oświetlenia na m² ze wszystkich pięter w budynku.
     *
     * @return średnia moc oświetlenia na m² lub {@code 0.0}, gdy budynek nie ma pięter
     */
    @Override
    public double getLightPerArea() {
        return floors.stream()
                .mapToDouble(Location::getLightPerArea)
                .average()
                .orElse(0.0);
    }

    /**
     * Oblicza średnie zużycie energii grzewczej na m³ ze wszystkich pięter w budynku.
     *
     * @return średnia energia grzewcza na m³ lub {@code 0.0}, gdy budynek nie ma pięter
     */
    @Override
    public double getHeatingPerCube() {
        return floors.stream()
                .mapToDouble(Location::getHeatingPerCube)
                .average()
                .orElse(0.0);
    }

    /**
     * Akceptuje wizytatora dla budynku oraz przekazuje go kolejno do wszystkich pięter.
     *
     * @param visitor wizytator implementujący {@link LocationVisitor}
     */
    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
        for (Floor floor : floors) {
            floor.accept(visitor);
        }
    }

    /**
     * Zwraca listę pięter należących do budynku.
     *
     * @return lista obiektów {@link Floor}
     */
    public List<Floor> getFloors() {
        return floors;
    }

    /**
     * Ustawia listę pięter budynku.
     *
     * @param floors lista pięter; w przypadku {@code null} ustawiana jest pusta lista
     */
    public void setFloors(List<Floor> floors) {
        this.floors = floors != null ? floors : new ArrayList<>();
    }
}