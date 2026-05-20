package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.repInterface.IStationRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StationRepository implements IStationRepository {

    // метод для додавання нової станції
    public StationEntity add(Connection conn, StationEntity station)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // створюємо в таблиці станцій новий запис
        String sql = "INSERT INTO Station (name, city, country) VALUES (?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setString(1, station.getName());
            pstmt.setString(2, station.getCity());
            pstmt.setString(3, station.getCountry());
            pstmt.executeUpdate();

            // виконуємо запит та вводимо в об'єкт-сутність згенерований id
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                station.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close(); // закриваємо потік
            return station;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод редагування станції
    public void update(Connection conn, StationEntity station)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // редагуємо в таблиці станцій запис з конкретним id
        String sql = "UPDATE Station SET name=?, city=?, country=? WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setString(1, station.getName());
            pstmt.setString(2, station.getCity());
            pstmt.setString(3, station.getCountry());
            pstmt.setInt(4, station.getId());

            // виконуємо запит
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод видалення станції
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "DELETE FROM Station WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод отримання списку всіх станцій
    public List<StationEntity> getAll(Connection conn) throws SQLException {
        List<StationEntity> stations = new ArrayList<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // збираємо всі станції
        String sql = "SELECT * FROM Station";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                StationEntity station = mapResultSetToEntity(rs);
                stations.add(station);
            }
            return stations;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для пошуку станції за назвою
    public List<StationEntity> findByName(Connection conn, String nameQuery)
            throws RailwayTransportationException {
        List<StationEntity> stations = new ArrayList<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // збираємо станції з потрібною назвою
        String sql = "SELECT * FROM Station WHERE name ILIKE ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + nameQuery + "%";
            pstmt.setString(1, searchPattern);

            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                stations.add(mapResultSetToEntity(rs));
            }
            return stations;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання станцій які не були застосовані в полях станції відправки
    // використовується IN
    public List<StationEntity> getStationsWithNoDepartures(Connection conn)
            throws RailwayTransportationException {
        List<StationEntity> stations = new ArrayList<>();
        String sql = "SELECT * FROM Station " +
                "WHERE id NOT IN (SELECT DISTINCT departure_station_id " +
                "FROM TransportationPlan WHERE departure_station_id IS NOT NULL)";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stations.add(mapResultSetToEntity(rs));
            }
            return stations;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання станцій які не були застосовані в полях станції приїзду
    // використовується EXISTS
    public List<StationEntity> getStationsWithNoArrivals(Connection conn)
            throws RailwayTransportationException {
        List<StationEntity> stations = new ArrayList<>();
        String sql = "SELECT s.* FROM Station s " +
                "WHERE NOT EXISTS (SELECT 1 FROM TransportationPlan tp " +
                "WHERE tp.destination_station_id = s.id)";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stations.add(mapResultSetToEntity(rs));
            }
            return stations;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // додатковий метод
    // встановлює поля з об'єкту сутності у запит до бази даних
    private StationEntity mapResultSetToEntity(ResultSet rs)
            throws RailwayTransportationException {
        try {
            StationEntity station = new StationEntity(); // створюємо новий об'єкт-сутності

            // зчитуємо та вводимо поля
            station.setId(rs.getInt("id"));
            station.setName(rs.getString("name"));
            station.setCity(rs.getString("city"));
            station.setCountry(rs.getString("country"));
            return station;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

}