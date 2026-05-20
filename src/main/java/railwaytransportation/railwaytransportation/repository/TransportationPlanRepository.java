package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.*;
import railwaytransportation.railwaytransportation.repInterface.ITransportationPlanRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransportationPlanRepository implements ITransportationPlanRepository {
    // метод для додавання плану транспортування
    public TransportationPlanEntity add(Connection conn, TransportationPlanEntity plan)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "INSERT INTO TransportationPlan (status, departure_date, arrival_date, " +
                "departure_station_id, destination_station_id, rolling_stock_id, contract_id) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // встановлюємо дані у запит
            setDataInPreparedStatement(pstmt, plan);

            // виконуємо запит та отримуємо згенерований ID
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                plan.setId(generatedKeys.getInt(1));
            }
            generatedKeys.close(); // закриваємо потік
            return plan;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }
    // метод для редагування плану
    public void update(Connection conn, TransportationPlanEntity plan)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "UPDATE TransportationPlan SET status = ?, departure_date = ?, " +
                "arrival_date = ?, departure_station_id = ?, destination_station_id = ?, " +
                "rolling_stock_id = ?, contract_id = ? WHERE id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // заповнюємо дані
            setDataInPreparedStatement(pstmt, plan);
            pstmt.setInt(8, plan.getId());

            // виконуємо запит
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрації планів
    public List<TransportationPlanEntity>
    getFiltered(Connection conn, TransportationPlanEntity filter)
            throws RailwayTransportationException {
        List<TransportationPlanEntity> plans = new ArrayList<>();// створюємо список для результатів

        // пишемо запит до бази даних
        StringBuilder sql = new StringBuilder(
                "SELECT tp.*, " +
                        "s_from.name as from_name, s_from.city as from_city, " +
                        "s_to.name as to_name, s_to.city as to_city, " +
                        "rs.type as rs_type, rs.status as rs_status " +
                        "FROM TransportationPlan tp " +
                        "JOIN Station s_from ON tp.departure_station_id = s_from.id " +
                        "JOIN Station s_to ON tp.destination_station_id = s_to.id " +
                        "LEFT JOIN RollingStock rs ON tp.rolling_stock_id = rs.id " +
                        "WHERE 1=1"
        );

        // додаємо умови фільтрації
        if (filter != null) {
            if (filter.getContract() != null && filter.getContract().getId() > 0) {
                sql.append(" AND tp.contract_id = ").append(filter.getContract().getId());
            }
            if (filter.getStatus() != null) {
                sql.append(" AND tp.status::text = '").append(filter.getStatus().name()).append("'");
            }

            if (filter.getDepartureDate() != null && filter.getArrivalDate() != null) {
                java.sql.Timestamp start = new java.sql.Timestamp(filter.getDepartureDate().getTime());
                java.sql.Timestamp end = new java.sql.Timestamp(filter.getArrivalDate().getTime());

                sql.append(" AND tp.departure_date BETWEEN '")
                        .append(start).append("' AND '")
                        .append(end).append("'");
            }
        }

        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql.toString())) {
            // Усередині методу getFiltered, там де while (rs.next())
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                TransportationPlanEntity plan = mapResultSetToEntity(rs);
                plan.setEmployees(getEmployeesForPlan(conn, plan.getId()));
                plans.add(plan);
            }
            return plans;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання списку працівників, призначених на план
    public List<EmployeeEntity> getEmployeesForPlan(Connection conn, int planId)
            throws RailwayTransportationException {
        List<EmployeeEntity> employees = new ArrayList<>();
        // пишемо запит до бази даних
        String sql = "SELECT e.* FROM Employee e " +
                "JOIN EmployeeTransportationPlanConnection etpc ON e.id = etpc.employee_id " +
                "WHERE etpc.transportation_plan_id = ?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо результат виконання запиту до бази даних та зберігаємо
            pstmt.setInt(1, planId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                EmployeeEntity emp = new EmployeeEntity();
                emp.setId(rs.getInt("id"));
                emp.setName(rs.getString("name"));
                emp.setEmail(rs.getString("email"));
                emp.setPhone(rs.getString("phone"));
                employees.add(emp);
            }
            rs.close(); // закриваємо потік
            return employees;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання зв'язку між працівником та планом
    public void addEmployeeToPlan(Connection conn, int planId, int employeeId)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "INSERT INTO EmployeeTransportationPlanConnection " +
                "(transportation_plan_id, employee_id) VALUES (?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо результат виконання запиту до бази даних та зберігаємо
            pstmt.setInt(1, planId);
            pstmt.setInt(2, employeeId);
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод видалення всіх працівників з плану
    public void removeAllEmployeesFromPlan(Connection conn, int planId)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        String sql = "DELETE FROM EmployeeTransportationPlanConnection WHERE transportation_plan_id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // записуємо дані та робимо запит
            pstmt.setInt(1, planId);
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання планів конкретного працівника
    public List<TransportationPlanEntity> getPlansForEmployee(Connection conn, int employeeId)
            throws RailwayTransportationException {
        List<TransportationPlanEntity> plans = new ArrayList<>();
        // пишемо запит до бази даних
        String sql = "SELECT tp.*, " +
                "s_from.name as from_name, s_from.city as from_city, " +
                "s_to.name as to_name, s_to.city as to_city, " +
                "rs.type as rs_type, rs.status as rs_status " +
                "FROM TransportationPlan tp " +
                "JOIN Station s_from ON tp.departure_station_id = s_from.id " +
                "JOIN Station s_to ON tp.destination_station_id = s_to.id " +
                "LEFT JOIN RollingStock rs ON tp.rolling_stock_id = rs.id " +
                "JOIN EmployeeTransportationPlanConnection etpc ON tp.id = etpc.transportation_plan_id " +
                "WHERE etpc.employee_id = ? AND tp.status::text IN ('READY', 'IN_TRANSIT')";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, employeeId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та зберігаємо
                TransportationPlanEntity plan = mapResultSetToEntity(rs);
                plan.setEmployees(getEmployeesForPlan(conn, plan.getId()));
                plans.add(plan);
            }
            rs.close(); // закриваємо потік
            return plans;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // допоміжний метод для мапінгу результату БД в сутність
    private TransportationPlanEntity mapResultSetToEntity(ResultSet rs)
            throws RailwayTransportationException {
        try {
            TransportationPlanEntity p = new TransportationPlanEntity();
            p.setId(rs.getInt("id"));
            p.setStatus(
                    railwaytransportation.railwaytransportation.enums.TransportationPlanStatus.valueOf(
                            rs.getString("status")
                    )
            );
            p.setDepartureDate(rs.getTimestamp("departure_date"));
            p.setArrivalDate(rs.getTimestamp("arrival_date"));

            StationEntity from = new StationEntity();
            from.setId(rs.getInt("departure_station_id"));
            from.setName(rs.getString("from_name"));
            from.setCity(rs.getString("from_city"));
            p.setDepartureStation(from);

            StationEntity to = new StationEntity();
            to.setId(rs.getInt("destination_station_id"));
            to.setName(rs.getString("to_name"));
            to.setCity(rs.getString("to_city"));
            p.setDestinationStation(to);

            int rsId = rs.getInt("rolling_stock_id");
            if (!rs.wasNull()) {
                RollingStockEntity rsEntity = new RollingStockEntity();
                rsEntity.setId(rsId);
                rsEntity.setType(
                        railwaytransportation.railwaytransportation.enums.RollingStockType.valueOf(
                                rs.getString("rs_type")
                        )
                );
                rsEntity.setStatus(
                        railwaytransportation.railwaytransportation.enums.RollingStockStatus.valueOf(
                                rs.getString("rs_status")
                        )
                );
                p.setRollingStock(rsEntity);
            }

            ContractEntity contract = new ContractEntity();
            contract.setId(rs.getInt("contract_id"));
            p.setContract(contract);

            return p;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // допоміжний метод для заповнення PreparedStatement
    private void setDataInPreparedStatement(PreparedStatement pstmt, TransportationPlanEntity plan)
            throws SQLException {
        pstmt.setObject(1, plan.getStatus().name(), java.sql.Types.OTHER);

        if (plan.getDepartureDate() != null) {
            pstmt.setTimestamp(2, new Timestamp(plan.getDepartureDate().getTime()));
        } else {
            pstmt.setNull(2, Types.TIMESTAMP);
        }

        if (plan.getArrivalDate() != null) {
            pstmt.setTimestamp(3, new Timestamp(plan.getArrivalDate().getTime()));
        } else {
            pstmt.setNull(3, Types.TIMESTAMP);
        }

        pstmt.setInt(4, plan.getDepartureStation().getId());
        pstmt.setInt(5, plan.getDestinationStation().getId());

        if (plan.getRollingStock() != null && plan.getRollingStock().getId() > 0) {
            pstmt.setInt(6, plan.getRollingStock().getId());
        } else {
            pstmt.setNull(6, Types.INTEGER);
        }

        pstmt.setInt(7, plan.getContract().getId());
    }
}
