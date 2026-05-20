package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.WasteEntity;

import java.sql.*;
import java.util.List;

public interface IWasteRepository {
    // метод для додавання витрати
    WasteEntity add(Connection conn, WasteEntity waste) throws RailwayTransportationException;

    // метод для редагування витрати
    void update(Connection conn, WasteEntity waste) throws RailwayTransportationException;

    // метод для фільтрації витрат (приймає об'єкт-сутність)
    List<WasteEntity> getFiltered(Connection conn, WasteEntity filter)
            throws RailwayTransportationException;
}
