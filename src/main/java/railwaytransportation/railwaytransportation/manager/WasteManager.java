package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.WasteEntity;
import railwaytransportation.railwaytransportation.repInterface.IStationRepository;
import railwaytransportation.railwaytransportation.repInterface.IWasteRepository;
import railwaytransportation.railwaytransportation.repository.StationRepository;
import railwaytransportation.railwaytransportation.repository.WasteRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class WasteManager {
    private final IWasteRepository wasteRepo;

    // конструктор за замовчуванням для роботи програми
    public WasteManager() {
        this.wasteRepo = new WasteRepository();
    }

    // конструктор для тестів
    public WasteManager(IWasteRepository wasteRepo) {
        this.wasteRepo = wasteRepo;
    }

    // метод для фільтрації витрат (приймає об'єкт-сутність)
    public List<WasteEntity> getFilteredWastes(WasteEntity filter) {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return wasteRepo.getFiltered(conn, filter);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання витрати
    public WasteEntity addWaste(WasteEntity waste) {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return wasteRepo.add(conn, waste);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування витрати
    public void updateWaste(WasteEntity waste) {
        try (Connection conn = DatabaseConnector.createConnection()) {
            wasteRepo.update(conn, waste);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
