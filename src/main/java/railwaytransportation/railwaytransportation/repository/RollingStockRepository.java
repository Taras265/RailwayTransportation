package railwaytransportation.railwaytransportation.repository;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.RollingStockType;
import railwaytransportation.railwaytransportation.repInterface.IRollingStockRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RollingStockRepository implements IRollingStockRepository {
    // метод для отримання всіх рухомих складів
    public List<RollingStockEntity> getAll(Connection conn)
            throws RailwayTransportationException {
        // виклик методу фільтрації без вказання фільтру
        return getFiltered(conn, new RollingStockEntity());
    }

    // метод для фільтрації вантажних складів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    public List<RollingStockEntity> getFiltered(Connection conn, RollingStockEntity stock)
            throws RailwayTransportationException {
        List<RollingStockEntity> stocks = new ArrayList<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        StringBuilder sql = new StringBuilder("SELECT * FROM RollingStock WHERE 1=1");

        RollingStockType type = stock.getType();
        RollingStockStatus status = stock.getStatus();

        // перевіряємо, за якими полями фільтрувати треба, а за якими - ні
        if (type != null) {
            sql.append(" AND type::text = ?");
        }
        if (status != null) {
            sql.append(" AND status::text = ?");
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {
            int paramIndex = 1;

            if (type != null) {
                pstmt.setString(paramIndex++, type.name());
            }
            if (status != null) {
                pstmt.setString(paramIndex, status.name());
            }

            // зчитуємо результат виконання запиту до бази даних та зберігаємо
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                stocks.add(mapResultSetToEntity(rs));
            }
            rs.close(); // закриваємо потік
            return stocks;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання вантажного складу
    public RollingStockEntity add(Connection conn, RollingStockEntity entity)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "INSERT INTO RollingStock " +
                "(type, weight_capacity, volume_capacity, manufacture_year, status)" +
                " VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            setDataInPreparedStatement(pstmt, entity);

            // виконуємо запит та вводимо в об'єкт-сутність згенерований id
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                entity.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close(); // закриваємо потік
            return entity; // повертаємо створений рухомий склад

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування вантажного складу
    public void update(Connection conn, RollingStockEntity entity)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "UPDATE RollingStock " +
                "SET type=?, weight_capacity=?, volume_capacity=?, manufacture_year=?, status=? " +
                "WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            setDataInPreparedStatement(pstmt, entity);
            pstmt.setInt(6, entity.getId());
            // виконуємо запит
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для видалення вантажного складу
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "DELETE FROM RollingStock WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання самого вантажопідйомного рухомого складу серед тих які на починці
    public List<RollingStockEntity> getMostPowerfulTrainsInRepair(Connection conn)
            throws RailwayTransportationException {
        List<RollingStockEntity> priorityRepairList = new ArrayList<>();
        String sql = "SELECT * FROM RollingStock WHERE status = 'REPAIR' " +
                "AND weight_capacity >= ALL " +
                "(SELECT weight_capacity FROM RollingStock WHERE status = 'REPAIR')";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                priorityRepairList.add(mapResultSetToEntity(rs));
            }
            return priorityRepairList;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // додатковий метод
    // переводить результат з запиту бази даних в об'єкт-сутності
    private RollingStockEntity mapResultSetToEntity(ResultSet rs)
            throws RailwayTransportationException {
        try {
            RollingStockEntity entity = new RollingStockEntity(); // створюємо новий об'єкт-сутності

            // зчитуємо та вводимо поля
            entity.setId(rs.getInt("id"));
            String typeStr = rs.getString("type");
            entity.setType(RollingStockType.valueOf(typeStr));
            entity.setWeightCapacity(rs.getDouble("weight_capacity"));
            entity.setVolumeCapacity(rs.getDouble("volume_capacity"));
            entity.setManufactureYear(rs.getInt("manufacture_year"));
            String statusStr = rs.getString("status");
            entity.setStatus(RollingStockStatus.valueOf(statusStr));

            return entity;
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // додатковий метод
    // встановлює поля з об'єкту сутності у запит до бази даних
    private void setDataInPreparedStatement(PreparedStatement pstmt, RollingStockEntity stock)
            throws SQLException {
        pstmt.setObject(1, stock.getType().name(), java.sql.Types.OTHER);
        pstmt.setDouble(2, stock.getWeightCapacity());
        pstmt.setDouble(3, stock.getVolumeCapacity());
        pstmt.setInt(4, stock.getManufactureYear());
        pstmt.setObject(5, stock.getStatus().name(), java.sql.Types.OTHER);
    }
}