package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;

import java.sql.*;
import java.util.List;

public interface IStationRepository {
    // метод для додавання нової станції
    public StationEntity add(Connection conn, StationEntity station)
            throws RailwayTransportationException;

    // метод редагування станції
    public void update(Connection conn, StationEntity station)
            throws RailwayTransportationException;

    // метод видалення станції
    public void delete(Connection conn, int id) throws RailwayTransportationException;

    // метод отримання списку всіх станцій
    public List<StationEntity> getAll(Connection conn) throws SQLException;

    // метод для пошуку станції за назвою
    public List<StationEntity> findByName(Connection conn, String nameQuery)
            throws RailwayTransportationException;

    // метод для отримання станцій які не були застосовані в полях станції відправки
    public List<StationEntity> getStationsWithNoDepartures(Connection conn)
            throws RailwayTransportationException;

    // метод для отримання станцій які не були застосовані в полях станції приїзду
    public List<StationEntity> getStationsWithNoArrivals(Connection conn)
            throws RailwayTransportationException;
}
