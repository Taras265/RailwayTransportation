package railwaytransportation.railwaytransportation.repository;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.repInterface.IEmployeeRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeRepository implements IEmployeeRepository {
    // метод для додавання робітника
    public EmployeeEntity add(Connection conn, EmployeeEntity employee)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // створюємо в таблиці робітників новий запис
        String sql = "INSERT INTO Employee (name, email, phone, role, password) " +
                "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getEmail());
            pstmt.setString(3, employee.getPhone());
            pstmt.setObject(4, employee.getRole().name(), java.sql.Types.OTHER);
            pstmt.setString(5, employee.getPassword());

            // виконуємо запит та вводимо в об'єкт-сутність згенерований id
            pstmt.executeUpdate();
            ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    employee.setId(generatedKeys.getInt(1));
                }
            generatedKeys.close(); // закриваємо потік
            return employee; // повертаємо створеного робітника
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування працівника
    public void update(Connection conn, EmployeeEntity employee) throws RailwayTransportationException {
        // пишемо запит до бази даних
        // оновлюємо в таблиці контрактів запис з визначеним id (без паролю)
        String sql = "UPDATE Employee SET name=?, email=?, phone=?, role=? WHERE id=?";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо з об'єкту-сутності дані та записуємо їх у запит
            pstmt.setString(1, employee.getName());
            pstmt.setString(2, employee.getEmail());
            pstmt.setString(3, employee.getPhone());
            pstmt.setObject(4, employee.getRole().name(), java.sql.Types.OTHER);
            pstmt.setInt(5, employee.getId());

            // виконуємо запит
            pstmt.executeUpdate();

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для пошуку робітника за електроною поштою
    public EmployeeEntity findByEmail(Connection conn, String email)
            throws RailwayTransportationException {
        // пишемо запит до бази даних
        // збираємо всіх клієнтів з визначеною поштою
        String sql = "SELECT * FROM Employee WHERE email = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // зчитуємо зі змінної пошту та записуємо її у запит
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                // зчитуємо результат виконання запиту до бази даних та повертаємо його
                return mapResultSetToEntity(rs);
            }
            rs.close(); // закриваємо потік
            return null;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання всіх працівників (адміна не рахуємо)
    public List<EmployeeEntity> getAll(Connection conn) throws RailwayTransportationException {
        List<EmployeeEntity> employees = new ArrayList<>(); // створюємо зміну для результату
        // пишемо запит до бази даних
        // збираємо всіх клієнтів, які не є адмінами
        String sql = "SELECT * FROM Employee WHERE role::text != 'ADMIN'";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // зчитуємо результат виконання запиту до бази даних та зберігаємо
            while (rs.next()) {
                employees.add(mapResultSetToEntity(rs));
            }
            return employees;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрацією (фільтруємо лише за роллю, тож приймаємо змінну,
    // а не як зазвичай об'єкт-сутність
    public List<EmployeeEntity> getFiltered(Connection conn, EmployeeRole role)
            throws RailwayTransportationException {
        List<EmployeeEntity> employees = new ArrayList<>();
        // Перевіряємо роль і додатково страхуємося від ADMIN
        String sql = "SELECT * FROM Employee WHERE role::text = ? AND role::text != 'ADMIN'";

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, role.name());
            ResultSet rs = pstmt.executeQuery();
            // зчитуємо результат виконання запиту до бази даних та зберігаємо
            while (rs.next()) {
                employees.add(mapResultSetToEntity(rs));
            }
            rs.close(); // закриваємо потік
            return employees;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для видалення робітника
    public void delete(Connection conn, int id) throws RailwayTransportationException {
        // пишемо запит до бази даних
        // видаляємо користувача з визначеним id
        String sql = "DELETE FROM Employee WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            // вставляємо дані та виконуємо запит
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання робітників які не були не в одному плані транспортування
    // використовується LEFT JOIN
    public List<EmployeeEntity> getIdleEmployees(Connection conn)
            throws RailwayTransportationException {
        List<EmployeeEntity> idleEmployees = new ArrayList<>();
        String sql = "SELECT e.* FROM Employee e " +
                "LEFT JOIN EmployeeTransportationPlanConnection ep ON e.id = ep.employee_id " +
                "WHERE ep.transportation_plan_id IS NULL AND e.role = 'TRANSPORT_OPERATOR'";

        try (Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                idleEmployees.add(mapResultSetToEntity(rs));
            }
            return idleEmployees;
        } catch (SQLException e) { // якщо помилка
            System.out.println(e.getMessage());
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // додатковий метод
    // переводить результат з запиту бази даних в об'єкт-сутності
    private EmployeeEntity mapResultSetToEntity(ResultSet rs)
            throws RailwayTransportationException {
        try {
            EmployeeEntity emp = new EmployeeEntity(); // створюємо новий об'єкт-сутності

            // зчитуємо та вводимо поля
            emp.setId(rs.getInt("id"));
            emp.setName(rs.getString("name"));
            emp.setEmail(rs.getString("email"));
            emp.setPhone(rs.getString("phone"));
            emp.setPassword(rs.getString("password"));

            // зчитуємо статус роль
            String roleStr = rs.getString("role");
            if (roleStr != null) {
                emp.setRole(EmployeeRole.valueOf(roleStr));
            }
            return emp;

        } catch (SQLException e) { // якщо помилка
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}