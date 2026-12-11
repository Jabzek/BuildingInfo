package pl.put.poznan.buildinginfo.logic;

/**
 * Abstrakcyjna klasa bazowa reprezentująca dowolną lokalizację w strukturze budynku
 * (np. budynek, piętro lub pomieszczenie) zgodnie ze wzorcem Kompozyt.
 */
public abstract class Location {

    private int id;
    private String name;

    /**
     * Tworzy pusty obiekt lokalizacji.
     */
    public Location() {
    }

    /**
     * Tworzy lokalizację o podanym identyfikatorze i nazwie.
     *
     * @param id   unikalny identyfikator lokalizacji
     * @param name nazwa lokalizacji
     */
    public Location(int id, String name) {
        this.id = id;
        this.name = name;
    }

    /**
     * Zwraca całkowitą powierzchnię lokalizacji.
     *
     * @return powierzchnia w metrach kwadratowych
     */
    public abstract double getArea();

    /**
     * Zwraca całkowitą kubaturę lokalizacji.
     *
     * @return kubatura w metrach sześciennych
     */
    public abstract double getCube();

    /**
     * Zwraca moc oświetlenia przypadającą na jednostkę powierzchni.
     *
     * @return moc oświetlenia na m²
     */
    public abstract double getLightPerArea();

    /**
     * Zwraca zużycie energii grzewczej przypadające na jednostkę kubatury.
     *
     * @return energia grzewcza na m³
     */
    public abstract double getHeatingPerCube();

    /**
     * Akceptuje wizytatora realizującego operację na lokalizacji.
     *
     * @param visitor wizytator implementujący {@link LocationVisitor}
     */
    public abstract void accept(LocationVisitor visitor);

    /**
     * Zwraca identyfikator lokalizacji.
     *
     * @return identyfikator lokalizacji
     */
    public int getId() {
        return id;
    }

    /**
     * Ustawia identyfikator lokalizacji.
     *
     * @param id nowy identyfikator lokalizacji
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Zwraca nazwę lokalizacji.
     *
     * @return nazwa lokalizacji
     */
    public String getName() {
        return name;
    }

    /**
     * Ustawia nazwę lokalizacji.
     *
     * @param name nowa nazwa lokalizacji
     */
    public void setName(String name) {
        this.name = name;
    }
}