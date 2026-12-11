package pl.put.poznan.buildinginfo.logic;

/**
 * Interfejs wizytatora (wzorzec Visitor) służący do wykonywania operacji
 * na strukturze hierarchicznej lokalizacji budynku.
 */
public interface LocationVisitor {

    /**
     * Odwiedza budynek.
     *
     * @param building odwiedzany obiekt budynku
     */
    void visit(Building building);

    /**
     * Odwiedza piętro.
     *
     * @param floor odwiedzany obiekt piętra
     */
    void visit(Floor floor);

    /**
     * Odwiedza pomieszczenie.
     *
     * @param room odwiedzany obiekt pomieszczenia
     */
    void visit(Room room);
}