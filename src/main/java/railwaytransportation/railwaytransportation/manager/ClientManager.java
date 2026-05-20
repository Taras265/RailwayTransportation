package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.repInterface.IClientRepository;
import railwaytransportation.railwaytransportation.repository.ClientRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ClientManager {
    private final IClientRepository clientRepo;

    // конструктор за замовчуванням для роботи програми
    public ClientManager() {
        this.clientRepo = new ClientRepository();
    }

    // конструктор для тестів
    public ClientManager(IClientRepository clientRepo) {
        this.clientRepo = clientRepo;
    }

    // метод для отримання всіх клієнтів
    public List<ClientEntity> getAllClients() throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return clientRepo.getAll(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для створення нового клієнта
    public ClientEntity addClient(ClientEntity client) throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return clientRepo.add(conn, client);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
