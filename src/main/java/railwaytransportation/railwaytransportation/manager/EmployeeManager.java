package railwaytransportation.railwaytransportation.manager;

import org.mindrot.jbcrypt.BCrypt;
import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.repInterface.IEmployeeRepository;
import railwaytransportation.railwaytransportation.repository.EmployeeRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class EmployeeManager {
    private final IEmployeeRepository employeeRepo;

    // конструктор за замовчуванням для роботи програми
    public EmployeeManager() {
        this.employeeRepo = new EmployeeRepository();
    }

    // конструктор для тестів
    public EmployeeManager(IEmployeeRepository employeeRepo) {
        this.employeeRepo = employeeRepo;
    }

    // метод для входу в систему
    public EmployeeEntity signIn(String email, String password)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            // шукаємо користувача за email
            EmployeeEntity employee = employeeRepo.findByEmail(conn, email);

            // якщо знайдено, перевіряємо чи збігається введений пароль з хешем у базі
            if (employee != null && BCrypt.checkpw(password, employee.getPassword())) {
                return employee; // успішний вхід
            }
            return null; // вхід не вдався
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання робітника
    public EmployeeEntity addEmployee(EmployeeEntity employee)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            // хешуємо пароль перед збереженням у базу
            String hashed = BCrypt.hashpw(employee.getPassword(), BCrypt.gensalt());
            employee.setPassword(hashed);

            return employeeRepo.add(conn, employee);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання всіх працівників (адміна не рахуємо)
    public List<EmployeeEntity> getAllEmployees()
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return employeeRepo.getAll(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрації (фільтруємо лише за роллю, тож приймаємо змінну,
    // а не як зазвичай об'єкт-сутність
    public List<EmployeeEntity> getFilteredEmployees(EmployeeRole role)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return employeeRepo.getFiltered(conn, role);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування працівника
    public void updateEmployee(EmployeeEntity employee)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            employeeRepo.update(conn, employee);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для видалення працівника
    public void deleteEmployee(int id)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            employeeRepo.delete(conn, id);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання станцій які не були застосовані в полях станції приїзду
    // використовується LEFT JOIN
    public List<EmployeeEntity> getIdleEmployees()
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return employeeRepo.getIdleEmployees(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}