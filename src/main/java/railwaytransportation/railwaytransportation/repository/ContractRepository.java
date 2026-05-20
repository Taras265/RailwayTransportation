package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.enums.CargoType;
import railwaytransportation.railwaytransportation.enums.ContractStatus;
import railwaytransportation.railwaytransportation.repInterface.IContractRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContractRepository implements IContractRepository {
    // метод для додавання контракту
    public ContractEntity add(Connection conn, ContractEntity contract)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // створюємо в таблиці контрактів новий запис
        String sql = "INSERT INTO Contract " +
                "(weight, volume, cargo_type, creation_date, " +
                "delivery_date, price, status, client_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            setDataInPreparedStatement(pstmt, contract);

            // виконуємо запит та вводимо в об'єкт-сутність згенерований id
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                contract.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close(); // закриваємо потік
            return contract; // повертаємо створений контракт

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування контракту
    public void update(Connection conn, ContractEntity contract)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // оновлюємо в таблиці контрактів запис з визначеним id
        String sql = "UPDATE Contract SET " +
                "weight=?, volume=?, cargo_type=?, creation_date=?, " +
                "delivery_date=?, price=?, status=?, client_id=? " +
                "WHERE id=?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            setDataInPreparedStatement(pstmt, contract);
            pstmt.setInt(9, contract.getId());
            // виконуємо запит
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання всіх контрактів
    public List<ContractEntity> getAll(Connection conn)
            throws RailwayTransportationException {
        return getFiltered(conn, null); // виклик методу фільтрації без вказання фільтру

    }

    // метод для фільтрації контрактів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    public List<ContractEntity> getFiltered(Connection conn, ContractEntity filter)
            throws RailwayTransportationException {
        List<ContractEntity> contracts = new ArrayList<>(); // створюємо зміну для результату

        // пишемо запит до бази даних
        StringBuilder sql = new StringBuilder(
                "SELECT c.*, cl.name as client_name, cl.email as client_email, cl.phone as client_phone " +
                        "FROM Contract c " +
                        "LEFT JOIN Client cl ON c.client_id = cl.id " +
                        "WHERE 1=1"
        );

        // перевіряємо, за якими полями фільтрувати треба, а за якими - ні
        if (filter != null) {
            if (filter.getStatus() != null)
                sql.append(" AND c.status::text = '").append(filter.getStatus().name()).append("'");
            if (filter.getCargoType() != null)
                sql.append(" AND c.cargo_type::text = '").append(filter.getCargoType().name()).append("'");
            if (filter.getClient() != null && filter.getClient().getId() > 0)
                sql.append(" AND c.client_id = ").append(filter.getClient().getId());
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                contracts.add(mapResultSetToEntity(rs));
            }
            return contracts;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // додатковий метод
    // переводить результат з запиту бази даних в об'єкт-сутності
    private ContractEntity mapResultSetToEntity(ResultSet rs) throws SQLException {
        ContractEntity c = new ContractEntity(); // створюємо новий об'єкт-сутності

        // зчитуємо та вводимо поля
        c.setId(rs.getInt("id"));
        c.setWeight(rs.getDouble("weight"));
        c.setVolume(rs.getDouble("volume"));

        // зчитуємо тип вантажу
        String typeStr = rs.getString("cargo_type");
        if (typeStr != null) c.setCargoType(CargoType.valueOf(typeStr));

        c.setCreationDate(rs.getDate("creation_date"));
        c.setDeliveryDate(rs.getDate("delivery_date"));
        c.setPrice(rs.getDouble("price"));

        // зчитуємо статус
        String statusStr = rs.getString("status");
        if (statusStr != null) c.setStatus(ContractStatus.valueOf(statusStr));

        // створюємо та заповнюємо додаткову до головної сутності контракту сутність клієнта
        railwaytransportation.railwaytransportation.entity.ClientEntity client =
                new railwaytransportation.railwaytransportation.entity.ClientEntity();
        client.setId(rs.getInt("client_id"));
        client.setName(rs.getString("client_name"));
        client.setEmail(rs.getString("client_email"));
        client.setPhone(rs.getString("client_phone"));

        c.setClient(client); // встановлюємо заповненого клієнта в контракт

        return c;
    }

    // додатковий метод
    // встановлює поля з об'єкту сутності у запит до бази даних
    private void setDataInPreparedStatement(PreparedStatement pstmt, ContractEntity c)
            throws SQLException {
        pstmt.setDouble(1, c.getWeight());
        pstmt.setDouble(2, c.getVolume());
        pstmt.setObject(3, c.getCargoType().name(), java.sql.Types.OTHER);
        pstmt.setDate(4, new java.sql.Date(c.getCreationDate().getTime()));
        pstmt.setDate(5, new java.sql.Date(c.getDeliveryDate().getTime()));
        pstmt.setDouble(6, c.getPrice());
        pstmt.setObject(7, c.getStatus().name(), java.sql.Types.OTHER);
        pstmt.setInt(8, c.getClient().getId());
    }
}