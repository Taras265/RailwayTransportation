package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;

import java.sql.*;
import java.util.List;

public interface IRollingStockRepository {
    // метод для отримання всіх рухомих складів
    List<RollingStockEntity> getAll(Connection conn)
            throws RailwayTransportationException;

    // метод для фільтрації вантажних складів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    List<RollingStockEntity> getFiltered(Connection conn, RollingStockEntity stock)
            throws RailwayTransportationException;

    // метод для додавання вантажного складу
    RollingStockEntity add(Connection conn, RollingStockEntity entity)
            throws RailwayTransportationException;

    // метод для редагування вантажного складу
    void update(Connection conn, RollingStockEntity entity)
            throws RailwayTransportationException;

    // метод для видалення вантажного складу
    void delete(Connection conn, int id) throws RailwayTransportationException;

    // метод для отримання самого вантажопідйомного рухомого складу серед тих які на починці
    List<RollingStockEntity> getMostPowerfulTrainsInRepair(Connection conn)
            throws RailwayTransportationException;
}
