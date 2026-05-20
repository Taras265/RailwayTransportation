package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.repInterface.IRollingStockRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FakeRollingStockRepository implements IRollingStockRepository {
    private final List<RollingStockEntity> rollingStocks = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public List<RollingStockEntity> getAll(Connection conn) throws RailwayTransportationException {
        return new ArrayList<>(rollingStocks);
    }

    @Override
    public List<RollingStockEntity> getFiltered(Connection conn, RollingStockEntity stock)
            throws RailwayTransportationException {
        return rollingStocks.stream()
                .filter(s -> stock.getType() == null || s.getType() == stock.getType())
                .filter(s -> stock.getStatus() == null || s.getStatus() == stock.getStatus())
                .collect(Collectors.toList());
    }

    @Override
    public RollingStockEntity add(Connection conn, RollingStockEntity entity)
            throws RailwayTransportationException {
        entity.setId(idCounter++);
        rollingStocks.add(entity);
        return entity;
    }

    @Override
    public void update(Connection conn, RollingStockEntity entity) throws RailwayTransportationException {
        for (int i = 0; i < rollingStocks.size(); i++) {
            if (rollingStocks.get(i).getId() == entity.getId()) {
                rollingStocks.set(i, entity);
                return;
            }
        }
        throw new RailwayTransportationException("Rolling stock not found with id: " + entity.getId());
    }

    @Override
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        rollingStocks.removeIf(s -> s.getId() == id);
    }

    @Override
    public List<RollingStockEntity> getMostPowerfulTrainsInRepair(Connection conn)
            throws RailwayTransportationException {
        List<RollingStockEntity> inRepair = rollingStocks.stream()
                .filter(s -> s.getStatus() == RollingStockStatus.REPAIR)
                .collect(Collectors.toList());

        if (inRepair.isEmpty()) {
            return new ArrayList<>();
        }

        double maxCapacity = inRepair.stream()
                .mapToDouble(RollingStockEntity::getWeightCapacity)
                .max()
                .orElse(0);

        return inRepair.stream()
                .filter(s -> s.getWeightCapacity() == maxCapacity)
                .collect(Collectors.toList());
    }
}