package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.repositoryFake.FakeClientRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ClientManagerTest {

    private static ClientManager manager;
    private static FakeClientRepository fakeClientRepo;

    @BeforeAll
    static void init() {
        fakeClientRepo = new FakeClientRepository();
        manager = new ClientManager(fakeClientRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка початкового стану списку клієнтів")
    void testInitialState() throws RailwayTransportationException {
        List<ClientEntity> all = manager.getAllClients();

        assertNotNull(all, "Список клієнтів не має бути null");
        assertTrue(all.isEmpty(), "На початку роботи список клієнтів має бути порожнім");
    }

    @Test
    @Order(2)
    @DisplayName("Успішне додавання нового клієнта")
    void testAddClient() throws RailwayTransportationException {
        // підготовка даних
        ClientEntity newClient = new ClientEntity();
        newClient.setName("Олександр Петренко");
        newClient.setEmail("petrenko@example.com");
        newClient.setPhone("+380671112233");

        int countBefore = manager.getAllClients().size();

        // виконання дії
        ClientEntity savedClient = manager.addClient(newClient);

        // перевірка результатів
        assertNotNull(savedClient,
                "Метод має повернути збереженого клієнта");
        assertTrue(savedClient.getId() > 0,
                "Клієнту має бути присвоєно коректний ID");
        assertEquals(countBefore + 1, manager.getAllClients().size(),
                "Кількість клієнтів у базі має збільшитися на 1");
        assertEquals("Олександр Петренко", savedClient.getName(),
                "Ім'я збереженого клієнта має збігатися");
    }

    @Test
    @Order(3)
    @DisplayName("Перевірка отримання повного списку клієнтів")
    void testGetAllClients() throws RailwayTransportationException {
        List<ClientEntity> all = manager.getAllClients();

        assertNotNull(all);
        assertEquals(1, all.size(), "У списку має бути один клієнт після додавання");

        ClientEntity clientFromList = all.get(0);
        assertEquals("Олександр Петренко", clientFromList.getName());
        assertEquals("petrenko@example.com", clientFromList.getEmail());
    }
}