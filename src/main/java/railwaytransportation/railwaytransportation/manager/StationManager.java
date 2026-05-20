package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.repInterface.IStationRepository;
import railwaytransportation.railwaytransportation.repository.StationRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class StationManager {
    private final IStationRepository stationRepo;

    // конструктор за замовчуванням для роботи програми
    public StationManager() {
        this.stationRepo = new StationRepository();
    }

    // конструктор для тестів
    public StationManager(IStationRepository stationRepo) {
        this.stationRepo = stationRepo;
    }

    // метод отримання списку всіх станцій
    public List<StationEntity> getAllStations() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stationRepo.getAll(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання нової станції
    public StationEntity addStation(StationEntity station) throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stationRepo.add(conn, station);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод редагування станції
    public void updateStation(StationEntity station) throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            stationRepo.update(conn, station);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод видалення станції
    public void deleteStation(int id) throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            stationRepo.delete(conn, id);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для пошуку станції за назвою
    public List<StationEntity> searchStations(String name) throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stationRepo.findByName(conn, name);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання станцій які не були застосовані в полях станції відправки
    // використовується IN
    public List<StationEntity> getStationsWithNoDepartures() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stationRepo.getStationsWithNoDepartures(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання станцій які не були застосовані в полях станції приїзду
    // використовується EXISTS
    public List<StationEntity> getStationsWithNoArrivals() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stationRepo.getStationsWithNoArrivals(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
