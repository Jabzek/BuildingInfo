package pl.put.poznan.buildinginfo.logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class HeatingLimitVisitor implements LocationVisitor {

    private static final Logger logger = LoggerFactory.getLogger(HeatingLimitVisitor.class);

    private final double limit;
    private final List<Room> exceedingRooms = new ArrayList<>();

    public HeatingLimitVisitor(double limit) {
        if (!Double.isFinite(limit)) {
            throw new IllegalArgumentException("Limit musi być liczbą skończoną");
        }
        this.limit = limit;
    }

    @Override
    public void visit(Building building) {
        if (building != null) {
            logger.debug("Odwiedzanie budynku id={}, name='{}'", building.getId(), building.getName());
        }
    }

    @Override
    public void visit(Floor floor) {
        if (floor != null) {
            logger.debug("Odwiedzanie piętra id={}, name='{}'", floor.getId(), floor.getName());
        }
    }

    @Override
    public void visit(Room room) {
        if (room == null) {
            return;
        }
        double heatingPerCube = room.getHeatingPerCube();
        if (heatingPerCube > limit) {
            logger.debug("Pomieszczenie id={}, name='{}' przekracza limit ({} > {})",
                    room.getId(), room.getName(), heatingPerCube, limit);
            exceedingRooms.add(room);
        } else {
            logger.debug("Pomieszczenie id={}, name='{}' mieści się w limicie ({} <= {})",
                    room.getId(), room.getName(), heatingPerCube, limit);
        }
    }

    public double getLimit() {
        return limit;
    }

    public List<Room> getExceedingRooms() {
        return Collections.unmodifiableList(exceedingRooms);
    }
}