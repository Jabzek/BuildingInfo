package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.List;

/**
 * Klasa reprezentująca piętro budynku (kompozyt we wzorcu Kompozyt),
 * agregująca listę znajdujących się na nim pomieszczeń ({@link Room}).
 */
public class Floor extends Location {

    private List<Room> rooms = new ArrayList<>();

    /**
     * Tworzy pusty obiekt piętra.
     */
    public Floor() {
    }

    /**
     * Tworzy piętro o podanym identyfikatorze, nazwie i liście pomieszczeń.
     *
     * @param id    unikalny identyfikator piętra
     * @param name  nazwa piętra
     * @param rooms lista pomieszczeń; w przypadku {@code null} inicjalizowana jako pusta lista
     */
    public Floor(int id, String name, List<Room> rooms) {
        super(id, name);
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }

    /**
     * Zwraca sumaryczną powierzchnię wszystkich pomieszczeń na piętrze.
     *
     * @return łączna powierzchnia w m²
     */
    @Override
    public double getArea() {
        return rooms.stream()
                .mapToDouble(Location::getArea)
                .sum();
    }

    /**
     * Zwraca sumaryczną kubaturę wszystkich pomieszczeń na piętrze.
     *
     * @return łączna kubatura w m³
     */
    @Override
    public double getCube() {
        return rooms.stream()
                .mapToDouble(Location::getCube)
                .sum();
    }

    /**
     * Oblicza średnią moc oświetlenia na m² ze wszystkich pomieszczeń na piętrze.
     *
     * @return średnia moc oświetlenia na m² lub {@code 0.0}, gdy piętro nie ma pomieszczeń
     */
    @Override
    public double getLightPerArea() {
        return rooms.stream()
                .mapToDouble(Location::getLightPerArea)
                .average()
                .orElse(0.0);
    }

    /**
     * Oblicza średnie zużycie energii grzewczej na m³ ze wszystkich pomieszczeń na piętrze.
     *
     * @return średnia energia grzewcza na m³ lub {@code 0.0}, gdy piętro nie ma pomieszczeń
     */
    @Override
    public double getHeatingPerCube() {
        return rooms.stream()
                .mapToDouble(Location::getHeatingPerCube)
                .average()
                .orElse(0.0);
    }

    /**
     * Akceptuje wizytatora dla piętra oraz przekazuje go kolejno do wszystkich pomieszczeń.
     *
     * @param visitor wizytator implementujący {@link LocationVisitor}
     */
    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
        for (Room room : rooms) {
            room.accept(visitor);
        }
    }

    /**
     * Zwraca listę pomieszczeń znajdujących się na piętrze.
     *
     * @return lista obiektów {@link Room}
     */
    public List<Room> getRooms() {
        return rooms;
    }

    /**
     * Ustawia listę pomieszczeń na piętrze.
     *
     * @param rooms lista pomieszczeń; w przypadku {@code null} ustawiana jest pusta lista
     */
    public void setRooms(List<Room> rooms) {
        this.rooms = rooms != null ? rooms : new ArrayList<>();
    }
}