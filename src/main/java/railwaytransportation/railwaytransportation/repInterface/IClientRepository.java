package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.entity.ContractEntity;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public interface IClientRepository {
    // метод для отримання всіх клієнтів
    List<ClientEntity> getAll(Connection connection)
            throws RailwayTransportationException;

    // метод для створення нового клієнта
    ClientEntity add(Connection connection, ClientEntity client)
            throws RailwayTransportationException;
}
