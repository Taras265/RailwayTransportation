package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.repositoryFake.FakeEmployeeRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeManagerTest {

    private EmployeeManager manager;
    private FakeEmployeeRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeEmployeeRepository();
        manager = new EmployeeManager(fakeRepo);
    }

    @Test
    @DisplayName("Перевірка початкового стану: список порожній")
    @Order(1)
    void testInitialState() throws RailwayTransportationException {
        List<EmployeeEntity> employees = manager.getAllEmployees();

        assertNotNull(employees, "Список не повинен бути null");
        assertTrue(employees.isEmpty(), "Початковий список має бути порожнім");
    }

    @Test
    @DisplayName("Перевірка додавання нового працівника")
    @Order(2)
    void testAddEmployee() throws RailwayTransportationException {
        EmployeeEntity emp = new EmployeeEntity();
        emp.setName("Іван Петренко");
        emp.setEmail("ivan@railway.com");
        emp.setPhone("+380991234567");
        emp.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        String rawPassword = "securePassword";
        emp.setPassword(rawPassword);

        EmployeeEntity saved = manager.addEmployee(emp);

        assertNotNull(saved.getId(), "Працівнику має бути присвоєно ID");
        assertNotEquals(rawPassword, saved.getPassword(), "Пароль повинен бути захешованим");
        assertTrue(BCrypt.checkpw(rawPassword, saved.getPassword()), "Хеш повинен відповідати паролю");
        assertEquals(1, manager.getAllEmployees().size(), "Кількість працівників має збільшитись на 1");
    }

    @Test
    @DisplayName("Перевірка входу в систему (signIn)")
    @Order(3)
    void testSignIn() throws RailwayTransportationException {
        String email = "auth@test.com";
        String password = "myPassword";

        EmployeeEntity emp = new EmployeeEntity();
        emp.setEmail(email);
        emp.setPassword(password);
        emp.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        manager.addEmployee(emp);

        EmployeeEntity signedIn = manager.signIn(email, password);
        assertNotNull(signedIn, "Вхід має бути успішним");
        assertEquals(email, signedIn.getEmail());

        EmployeeEntity failed = manager.signIn(email, "wrongPass");
        assertNull(failed, "Вхід з невірним паролем має повернути null");
    }

    @Test
    @DisplayName("Перевірка фільтрації за роллю")
    @Order(4)
    void testFiltering() throws RailwayTransportationException {
        EmployeeEntity e1 = new EmployeeEntity();
        e1.setName("Оператор 1");
        e1.setEmail("op1@test.com");
        e1.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        e1.setPassword("1");
        manager.addEmployee(e1);
        EmployeeEntity e2 = new EmployeeEntity();
        e2.setName("Адмін 1");
        e2.setEmail("admin1@test.com");
        e2.setRole(EmployeeRole.ADMIN);
        e2.setPassword("1");
        manager.addEmployee(e2);

        List<EmployeeEntity> operators = manager.getFilteredEmployees(EmployeeRole.TRANSPORT_OPERATOR);

        assertEquals(1, operators.size(), "Має бути знайдено рівно 1 оператора");
        assertEquals(EmployeeRole.TRANSPORT_OPERATOR, operators.get(0).getRole());

        assertNotNull(manager.getAllEmployees());
    }

    @Test
    @DisplayName("Перевірка модифікації та видалення")
    @Order(5)
    void testUpdateAndDelete() throws RailwayTransportationException {
        EmployeeEntity emp = new EmployeeEntity();
        emp.setName("Початкове Ім'я");
        emp.setPassword("1");
        emp.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        EmployeeEntity saved = manager.addEmployee(emp);

        saved.setName("Оновлене Ім'я");
        manager.updateEmployee(saved);

        EmployeeEntity updated = manager.getAllEmployees().get(0);
        assertEquals("Оновлене Ім'я", updated.getName(), "Дані мають бути оновлені");

        manager.deleteEmployee(saved.getId());
        assertTrue(manager.getAllEmployees().isEmpty(), "Після видалення база має бути порожньою");
    }

    @Test
    @DisplayName("Перевірка пошуку вільних працівників")
    @Order(6)
    void testGetIdleEmployees() throws RailwayTransportationException {
        EmployeeEntity emp = new EmployeeEntity();
        emp.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        emp.setPassword("1");
        manager.addEmployee(emp);

        List<EmployeeEntity> idle = manager.getIdleEmployees();

        assertNotNull(idle);
        assertFalse(idle.isEmpty());
        assertEquals(EmployeeRole.TRANSPORT_OPERATOR, idle.get(0).getRole());
    }
}