package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.repositoryFake.FakeEmployeeRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeManagerSignInTest {

    private FakeEmployeeRepository fakeRepo;
    private EmployeeManager manager;
    private final String testEmail = "test@railway.com";
    private final String rawPassword = "password123";

    @BeforeEach
    void setUp() throws RailwayTransportationException {
        fakeRepo = new FakeEmployeeRepository();
        manager = new EmployeeManager(fakeRepo);

        EmployeeEntity employee = new EmployeeEntity();
        employee.setEmail(testEmail);
        employee.setName("Test User");
        employee.setRole(EmployeeRole.TRANSPORT_OPERATOR);
        employee.setPassword(BCrypt.hashpw(rawPassword, BCrypt.gensalt()));

        fakeRepo.add(null, employee);
    }

    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        EmployeeEntity result = manager.signIn(testEmail, rawPassword);

        assertNotNull(result, "Користувач повинен бути знайдений");
        assertEquals(testEmail, result.getEmail(), "Email повинен збігатися");
    }

    @Test
    void test2() throws RailwayTransportationException { // шлях 2
        EmployeeEntity result = manager.signIn(testEmail, "wrong_password");

        assertNull(result, "Вхід повинен бути відхилений (null)");
    }

    @Test
    void test3() { // шлях 3
        // імітуємо критичну помилку БД через анонімний клас
        FakeEmployeeRepository breakingRepo = new FakeEmployeeRepository() {
            @Override
            public EmployeeEntity findByEmail(Connection conn, String email) throws RailwayTransportationException {
                throw new RailwayTransportationException("SQL Error: Connection lost");
            }
        };
        EmployeeManager faultManager = new EmployeeManager(breakingRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.signIn(testEmail, rawPassword);
        }, "Метод має прокинути виключення при помилці запиту");
    }
}