package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.repositoryFake.FakeClientRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class ClientManagerAddClientTest {
    private FakeClientRepository fakeClientRepo;
    private ClientManager manager;

    @BeforeEach
    void setUp() { // попереднє налаштування
        fakeClientRepo = new FakeClientRepository();
        manager = new ClientManager(fakeClientRepo);
    }

    // тест 1. робочі дані
    @Test
    void test1() throws RailwayTransportationException {
        // Підготовка даних
        ClientEntity client = new ClientEntity();
        client.setName("Іван Іванов");
        client.setEmail("ivan@example.com");
        client.setPhone("+380501234567");

        // Виклик методу
        ClientEntity result = manager.addClient(client);

        // Перевірка результатів
        assertNotNull(result, "Об'єкт клієнта не має бути null");
        assertEquals(1, result.getId(), "ID першого клієнта має бути 1");
        assertEquals(1, fakeClientRepo.count(), "Кількість клієнтів у базі має бути 1");
        assertEquals("Іван Іванов", result.getName());
    }

    // тест 2. помилка у запиті до бази даних
    @Test
    void test2() {
        // імітуємо збій
        FakeClientRepository breakingRepo = new FakeClientRepository() {
            @Override
            public ClientEntity add(Connection connection, ClientEntity client) throws RailwayTransportationException {
                throw new RailwayTransportationException("SQL Error: Insert failed");
            }
        };

        ClientManager faultManager = new ClientManager(breakingRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addClient(new ClientEntity());
        }, "Метод має прокинути виключення при помилці запиту");
    }
}