package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;

import java.sql.Connection;
import java.util.*;

public interface IAnalystRepository {
    // метод для отримання "топ" найкращих операторів транспорту
    // (чим частіше брав участь у різних перевезеннях, тим краще)
    Map<String, Integer> getTopEmployees(Connection conn)
            throws RailwayTransportationException;

    // метод для отримання глобального фінансового звіту
    Map<String, Double> getGlobalFinancials(Connection conn)
            throws RailwayTransportationException;

    // метод для отримання фінансового звіту по контрактам
    List<Map<String, Object>> getContractsFinancials(Connection conn)
            throws RailwayTransportationException;

    // метод, який повертає статистику рухомих складів за статусами
    Map<String, Integer> getRollingStockStats(Connection conn)
            throws RailwayTransportationException;

    // метод для отримання самих популярних станцій
    Map<String, String> getPopularStations(Connection conn)
            throws RailwayTransportationException;

    // метод для отримання ризиків
    List<Map<String, String>> getGeneralRiskReport(Connection conn)
            throws RailwayTransportationException;
}
