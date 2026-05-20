package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;

import java.sql.*;
import java.util.List;

public interface IEmployeeRepository {
    EmployeeEntity add(Connection conn, EmployeeEntity employee)
            throws RailwayTransportationException;

    // метод для редагування працівника
    void update(Connection conn, EmployeeEntity employee) throws RailwayTransportationException;

    // метод для пошуку робітника за електроною поштою
    EmployeeEntity findByEmail(Connection conn, String email)
            throws RailwayTransportationException;

    // метод для отримання всіх працівників (адміна не рахуємо)
    List<EmployeeEntity> getAll(Connection conn) throws RailwayTransportationException;

    // метод для фільтрацією (фільтруємо лише за роллю, тож приймаємо змінну,
    // а не як зазвичай об'єкт-сутність
    List<EmployeeEntity> getFiltered(Connection conn, EmployeeRole role)
            throws RailwayTransportationException;

    // метод для видалення робітника
    void delete(Connection conn, int id) throws RailwayTransportationException;

    // метод для отримання робітників які не були не в одному плані транспортування
    // використовується LEFT JOIN
    List<EmployeeEntity> getIdleEmployees(Connection conn)
            throws RailwayTransportationException;
}
