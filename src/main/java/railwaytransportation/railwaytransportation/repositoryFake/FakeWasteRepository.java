package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.WasteEntity;
import railwaytransportation.railwaytransportation.repInterface.IWasteRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


public class FakeWasteRepository implements IWasteRepository {

    private final List<WasteEntity> wastes = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public WasteEntity add(Connection conn, WasteEntity waste) throws RailwayTransportationException {
        waste.setId(idCounter++);
        wastes.add(waste);
        return waste;
    }

    @Override
    public void update(Connection conn, WasteEntity waste) throws RailwayTransportationException {
        for (int i = 0; i < wastes.size(); i++) {
            if (wastes.get(i).getId() == waste.getId()) {
                wastes.set(i, waste);
                return;
            }
        }
        throw new RailwayTransportationException("Витрату з ID " +
                waste.getId() + " не знайдено для оновлення.");
    }

    @Override
    public List<WasteEntity> getFiltered(Connection conn, WasteEntity filter)
            throws RailwayTransportationException {
        if (filter == null) {
            return new ArrayList<>(wastes);
        }

        return wastes.stream()
                .filter(w -> filter.getWasteType() == null || w.getWasteType() ==
                        filter.getWasteType())
                .filter(w -> filter.getTransportationPlan() == null ||
                        filter.getTransportationPlan().getId() <= 0 ||
                        (w.getTransportationPlan() != null &&
                                w.getTransportationPlan().getId() ==
                                        filter.getTransportationPlan().getId()))
                .collect(Collectors.toList());
    }
}