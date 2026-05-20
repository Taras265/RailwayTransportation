package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.repInterface.IStationRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FakeStationRepository implements IStationRepository {
    private final List<StationEntity> stations = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public StationEntity add(Connection conn, StationEntity station) throws RailwayTransportationException {
        station.setId(idCounter++);
        stations.add(station);
        return station;
    }

    @Override
    public void update(Connection conn, StationEntity station) throws RailwayTransportationException {
        for (int i = 0; i < stations.size(); i++) {
            if (stations.get(i).getId() == station.getId()) {
                stations.set(i, station);
                return;
            }
        }
        throw new RailwayTransportationException("Station not found with id: " + station.getId());
    }

    @Override
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        stations.removeIf(s -> s.getId() == id);
    }

    @Override
    public List<StationEntity> getAll(Connection conn) throws SQLException {
        return new ArrayList<>(stations);
    }

    @Override
    public List<StationEntity> findByName(Connection conn, String nameQuery) throws RailwayTransportationException {
        String lowerQuery = nameQuery.toLowerCase();
        return stations.stream()
                .filter(s -> s.getName().toLowerCase().contains(lowerQuery))
                .collect(Collectors.toList());
    }

    @Override
    public List<StationEntity> getStationsWithNoDepartures(Connection conn) throws RailwayTransportationException {
        return new ArrayList<>(stations);
    }

    @Override
    public List<StationEntity> getStationsWithNoArrivals(Connection conn) throws RailwayTransportationException {
        return new ArrayList<>(stations);
    }
}