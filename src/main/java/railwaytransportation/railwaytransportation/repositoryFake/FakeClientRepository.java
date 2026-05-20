package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.repInterface.IClientRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;

public class FakeClientRepository implements IClientRepository {
    // "база даних" у пам'яті
    private final List<ClientEntity> clients = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public List<ClientEntity> getAll(Connection connection) throws RailwayTransportationException {
        return new ArrayList<>(clients);
    }

    @Override
    public ClientEntity add(Connection connection, ClientEntity client) throws RailwayTransportationException {
        client.setId(idCounter++);
        clients.add(client);

        return client;
    }

    public int count() {
        return clients.size();
    }
}