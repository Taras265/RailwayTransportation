package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;

import java.sql.Connection;
import java.util.List;

public interface IContractRepository {
    // метод для додавання контракту
    ContractEntity add(Connection conn, ContractEntity contract)
            throws RailwayTransportationException;

    // метод для редагування контракту
    void update(Connection conn, ContractEntity contract)
            throws RailwayTransportationException;

    // метод для отримання всіх контрактів
    List<ContractEntity> getAll(Connection conn)
            throws RailwayTransportationException;

    // метод для фільтрації контрактів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    List<ContractEntity> getFiltered(Connection conn, ContractEntity filter)
            throws RailwayTransportationException;
}
