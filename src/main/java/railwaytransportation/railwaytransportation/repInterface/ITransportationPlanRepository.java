package railwaytransportation.railwaytransportation.repInterface;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;

import java.sql.Connection;
import java.util.List;

public interface ITransportationPlanRepository {
    // метод для додавання плану транспортування
    TransportationPlanEntity add(Connection conn, TransportationPlanEntity plan)
            throws RailwayTransportationException;

    // метод для редагування плану
    void update(Connection conn, TransportationPlanEntity plan)
            throws RailwayTransportationException;

    // метод для фільтрації планів
    List<TransportationPlanEntity>
    getFiltered(Connection conn, TransportationPlanEntity filter)
            throws RailwayTransportationException;

    // метод для отримання списку працівників, призначених на план
    List<EmployeeEntity> getEmployeesForPlan(Connection conn, int planId)
            throws RailwayTransportationException;

    // метод для додавання зв'язку між працівником та планом
    void addEmployeeToPlan(Connection conn, int planId, int employeeId)
            throws RailwayTransportationException;

    // метод видалення всіх працівників з плану
    void removeAllEmployeesFromPlan(Connection conn, int planId)
            throws RailwayTransportationException;

    // метод для отримання планів конкретного працівника
    List<TransportationPlanEntity> getPlansForEmployee(Connection conn, int employeeId)
            throws RailwayTransportationException;
}
