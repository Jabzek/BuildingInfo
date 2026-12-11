package pl.put.poznan.buildinginfo.logic;

/**
 * Klasa reprezentująca pojedyncze pomieszczenie w strukturze budynku
 * (liść we wzorcu Kompozyt). Przechowuje parametry powierzchni, kubatury,
 * ogrzewania oraz oświetlenia.
 */
public class Room extends Location {

    private double area;
    private double cube;
    private double heating;
    private double light;

    /**
     * Tworzy pusty obiekt pomieszczenia.
     */
    public Room() {
    }

    /**
     * Tworzy pomieszczenie o podanych parametrach fizycznych i energetycznych.
     *
     * @param id      unikalny identyfikator pomieszczenia
     * @param name    nazwa pomieszczenia
     * @param area    powierzchnia pomieszczenia w m²
     * @param cube    kubatura pomieszczenia w m³
     * @param heating moc/zużycie ogrzewania
     * @param light   moc oświetlenia
     */
    public Room(int id, String name, double area, double cube, double heating, double light) {
        super(id, name);
        this.area = area;
        this.cube = cube;
        this.heating = heating;
        this.light = light;
    }

    /**
     * Zwraca powierzchnię pomieszczenia.
     *
     * @return powierzchnia w m²
     */
    @Override
    public double getArea() {
        return area;
    }

    /**
     * Zwraca kubaturę pomieszczenia.
     *
     * @return kubatura w m³
     */
    @Override
    public double getCube() {
        return cube;
    }

    /**
     * Oblicza moc oświetlenia przypadającą na jednostkę powierzchni.
     *
     * @return moc oświetlenia na m² lub {@code 0.0}, gdy powierzchnia jest niedodatnia
     */
    @Override
    public double getLightPerArea() {
        return area > 0 ? light / area : 0.0;
    }

    /**
     * Oblicza zużycie energii grzewczej przypadające na jednostkę kubatury.
     *
     * @return energia grzewcza na m³ lub {@code 0.0}, gdy kubatura jest niedodatnia
     */
    @Override
    public double getHeatingPerCube() {
        return cube > 0 ? heating / cube : 0.0;
    }

    /**
     * Akceptuje wizytatora i wywołuje na nim operację dla tego pomieszczenia.
     *
     * @param visitor wizytator implementujący {@link LocationVisitor}
     */
    @Override
    public void accept(LocationVisitor visitor) {
        visitor.visit(this);
    }

    /**
     * Ustawia powierzchnię pomieszczenia.
     *
     * @param area powierzchnia w m²
     */
    public void setArea(double area) {
        this.area = area;
    }

    /**
     * Ustawia kubaturę pomieszczenia.
     *
     * @param cube kubatura w m³
     */
    public void setCube(double cube) {
        this.cube = cube;
    }

    /**
     * Zwraca wartość ogrzewania pomieszczenia.
     *
     * @return wartość ogrzewania
     */
    public double getHeating() {
        return heating;
    }

    /**
     * Ustawia wartość ogrzewania pomieszczenia.
     *
     * @param heating nowa wartość ogrzewania
     */
    public void setHeating(double heating) {
        this.heating = heating;
    }

    /**
     * Zwraca wartość oświetlenia pomieszczenia.
     *
     * @return moc oświetlenia
     */
    public double getLight() {
        return light;
    }

    /**
     * Ustawia wartość oświetlenia pomieszczenia.
     *
     * @param light nowa moc oświetlenia
     */
    public void setLight(double light) {
        this.light = light;
    }
}