package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.repInterface.IRollingStockRepository;
import railwaytransportation.railwaytransportation.repository.RollingStockRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class RollingStockManager {
    private final IRollingStockRepository stockRepo;

    // конструктор за замовчуванням для роботи програми
    public RollingStockManager() {
        this.stockRepo = new RollingStockRepository();
    }

    // конструктор для тестів
    public RollingStockManager(IRollingStockRepository stockRepo) {
        this.stockRepo = stockRepo;
    }

    // метод для отримання всіх контрактів
    public List<RollingStockEntity> getAllStocks() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stockRepo.getAll(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання вантажного складу
    public RollingStockEntity addStock(RollingStockEntity stock)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stockRepo.add(conn, stock);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрації вантажних складів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    public List<RollingStockEntity> getFilteredStocks(RollingStockEntity stock)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stockRepo.getFiltered(conn, stock);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування вантажного складу
    public void updateStock(RollingStockEntity stock)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            stockRepo.update(conn, stock);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання самого вантажопідйомного рухомого складу серед тих які на починці
    public List<RollingStockEntity> getMostPowerfulTrainsInRepair()
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return stockRepo.getMostPowerfulTrainsInRepair(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для видалення вантажного складу
    public void deleteStock(int id)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            stockRepo.delete(conn, id);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
