package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.repInterface.IAnalystRepository;

import java.sql.*;
import java.util.*;

public class AnalystRepository implements IAnalystRepository {
    // метод для отримання "топ" найкращих операторів транспорту
    // (чим частіше брав участь у різних перевезеннях, тим краще)
    public Map<String, Integer> getTopEmployees(Connection conn)
            throws RailwayTransportationException {
        Map<String, Integer> result = new LinkedHashMap<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // об'єднуємо працівників з планами перевезень, групуємо за id та сортуємо
        // за спаданням, лімітуючи результат 10 записами
        String sql = "SELECT e.name, COUNT(etpc.transportation_plan_id) as trip_count " +
                "FROM Employee e " +
                "JOIN EmployeeTransportationPlanConnection etpc ON e.id = etpc.employee_id " +
                "GROUP BY e.id, e.name " +
                "ORDER BY trip_count DESC LIMIT 10";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                // зчитуємо ім'я та кількість поїздок, та записуємо в зміну, яку повертаємо
                result.put(rs.getString("name"), rs.getInt("trip_count"));
            }
            return result;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання глобального фінансового звіту
    public Map<String, Double> getGlobalFinancials(Connection conn)
            throws RailwayTransportationException {
        Map<String, Double> totals = new HashMap<>();
        String sql = "SELECT SUM(DISTINCT c.price) as income, SUM(w.amount) as waste " +
                "FROM Contract c " +
                "LEFT JOIN TransportationPlan tp ON c.id = tp.contract_id " +
                "LEFT JOIN Waste w ON tp.id = w.transportation_plan_id";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                double income = rs.getDouble("income");
                double waste = rs.getDouble("waste");
                totals.put("totalIncome", income);
                totals.put("totalWaste", waste);
                totals.put("totalProfit", income - waste);
            }
            return totals;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання фінансового звіту по контрактам
    public List<Map<String, Object>> getContractsFinancials(Connection conn)
            throws RailwayTransportationException {
        List<Map<String, Object>> result = new ArrayList<>();
        String sql = "SELECT c.id, c.price, " +
                "(SELECT COALESCE(SUM(amount), 0) FROM Waste w " +
                " JOIN TransportationPlan tp ON w.transportation_plan_id = tp.id " +
                " WHERE tp.contract_id = c.id) as total_waste " +
                "FROM Contract c";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Map<String, Object> row = new HashMap<>();
                double price = rs.getDouble("price");
                double waste = rs.getDouble("total_waste");
                row.put("id", rs.getInt("id"));
                row.put("income", price);
                row.put("waste", waste);
                row.put("profit", price - waste);
                result.add(row);
            }
            return result;
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод, який повертає статистику рухомих складів за статусами
    public Map<String, Integer> getRollingStockStats(Connection conn)
            throws RailwayTransportationException {
        Map<String, Integer> stats = new HashMap<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // групуємо всі записи таблиці рухомого складу за статусом
        String sql = "SELECT status, COUNT(*) as count FROM RollingStock GROUP BY status";
        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                stats.put(rs.getString("status"), rs.getInt("count"));
            }
            return stats;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання самих популярних станцій
    public Map<String, String> getPopularStations(Connection conn)
            throws RailwayTransportationException {
        Map<String, String> result = new HashMap<>(); // створюємо зміну для результату

        // пишемо запит до бази даних
        // пошук станції, з якої починається найчастіше маршрут плану перевезення
        String sqlFrom = "SELECT s.name, s.city FROM Station s " +
                "JOIN TransportationPlan tp ON s.id = tp.departure_station_id " +
                "GROUP BY s.id, s.name, s.city ORDER BY COUNT(*) DESC LIMIT 1";

        // пишемо другий запит до бази даних
        // пошук станції, на якій закінчується найчастіше маршрут плану перевезення
        String sqlTo = "SELECT s.name, s.city FROM Station s " +
                "JOIN TransportationPlan tp ON s.id = tp.destination_station_id " +
                "GROUP BY s.id, s.name, s.city ORDER BY COUNT(*) DESC LIMIT 1";

        try (Statement stmt = conn.createStatement()) {
            // Форматуємо результат як "Назва (Місто)"
            try (ResultSet rs = stmt.executeQuery(sqlFrom)) {
                if (rs.next()) {
                    // зчитуємо результат виконання першого запиту до бази даних та зберігаємо
                    result.put("popularFrom", rs.getString("name")
                            + " (" + rs.getString("city") + ")");
                }
            } catch (SQLException e) { // якщо помилка
                throw new RailwayTransportationException(e.getMessage());
            }

            ResultSet rs = stmt.executeQuery(sqlTo);
            if (rs.next()) {
                // зчитуємо результат виконання другого запиту до бази даних та зберігаємо
                result.put("popularTo", rs.getString("name")
                        + " (" + rs.getString("city") + ")");
            }
            rs.close();
            return result;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання ризиків
    public List<Map<String, String>> getGeneralRiskReport(Connection conn)
            throws RailwayTransportationException {
        List<Map<String, String>> risks = new ArrayList<>();
        String sql = """
        SELECT name AS object_name, 'Вільний оператор (простій)' AS risk_type 
        FROM Employee e
        LEFT JOIN EmployeeTransportationPlanConnection ep ON e.id = ep.employee_id
        WHERE ep.transportation_plan_id IS NULL AND e.role = 'TRANSPORT_OPERATOR'
        UNION
        SELECT name AS object_name, 'Станція без відправлень' AS risk_type 
        FROM Station 
        WHERE id NOT IN (SELECT DISTINCT departure_station_id FROM TransportationPlan 
                                                              WHERE departure_station_id IS NOT NULL)
        UNION
        SELECT name AS object_name, 'Станція без прибуття' AS risk_type 
        FROM Station s 
        WHERE NOT EXISTS (SELECT 1 FROM TransportationPlan tp WHERE tp.destination_station_id = s.id)
        UNION
        SELECT type || ' (№' || id || ')' AS object_name, 'Техніка в ремонті' AS risk_type 
        FROM RollingStock 
        WHERE status = 'REPAIR'
        """;

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                risks.add(Map.of(
                        "object", rs.getString("object_name"),
                        "risk", rs.getString("risk_type")
                ));
            }
            return risks;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}