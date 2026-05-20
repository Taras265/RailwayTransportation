package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.repInterface.IAnalystRepository;
import railwaytransportation.railwaytransportation.repository.AnalystRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.*;

public class AnalystManager {
    private final IAnalystRepository analystRepo;

    // конструктор за замовчуванням для роботи програми
    public AnalystManager() {
        this.analystRepo = new AnalystRepository();
    }

    // конструктор для тестів
    public AnalystManager(IAnalystRepository analystRepo) {
        this.analystRepo = analystRepo;
    }

    // метод для отримання "топ" найкращих операторів транспорту
    // (чим частіше брав участь у різних перевезеннях, тим краще)
    public Map<String, Integer> getTopEmployees() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getTopEmployees(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання глобального фінансового звіту
    public Map<String, Double> getGlobalFinancials() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getGlobalFinancials(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання фінансового звіту по контрактам
    public List<Map<String, Object>> getContractStats() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getContractsFinancials(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод, який повертає статистику рухомих складів за статусами
    public Map<String, Integer> getTrainStats() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getRollingStockStats(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання самих популярних станцій
    public Map<String, String> getStationStats() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getPopularStations(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }


    // метод для отримання ризиків
    public List<Map<String, String>> getGeneralRiskReport()
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return analystRepo.getGeneralRiskReport(conn);

        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}