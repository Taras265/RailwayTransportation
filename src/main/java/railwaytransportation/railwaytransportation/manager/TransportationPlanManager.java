package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.repInterface.IRollingStockRepository;
import railwaytransportation.railwaytransportation.repInterface.ITransportationPlanRepository;
import railwaytransportation.railwaytransportation.repository.RollingStockRepository;
import railwaytransportation.railwaytransportation.repository.TransportationPlanRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class TransportationPlanManager {
    private final ITransportationPlanRepository planRepo;
    private final IRollingStockRepository stockRepo;

    // конструктор за замовчуванням для роботи програми
    public TransportationPlanManager() {
        this.stockRepo = new RollingStockRepository();
        this.planRepo = new TransportationPlanRepository();
    }

    // конструктор для тестів
    public TransportationPlanManager(ITransportationPlanRepository planRepo,
                                     IRollingStockRepository stockRepo) {
        this.stockRepo = stockRepo;
        this.planRepo = planRepo;
    }

    // метод для фільтрації планів
    public List<TransportationPlanEntity> getFilteredPlans(TransportationPlanEntity filter)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return planRepo.getFiltered(conn, filter);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання плану транспортування
    public TransportationPlanEntity addPlan(TransportationPlanEntity plan)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return planRepo.add(conn, plan);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для оновлення плану
    public void updatePlan(TransportationPlanEntity plan, List<Integer> newEmployeeIds)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            // вимикаємо авто коміт щоб, якщо що, відкатити зміни
            conn.setAutoCommit(false);
            try {
                // оновлюємо основні дані плану
                planRepo.update(conn, plan);

                // видаляємо стару прив'язку працівників
                planRepo.removeAllEmployeesFromPlan(conn, plan.getId());

                // додаємо актуальний список працівників
                if (newEmployeeIds != null) {
                    for (Integer empId : newEmployeeIds) {
                        planRepo.addEmployeeToPlan(conn, plan.getId(), empId);
                    }
                }

                conn.commit(); // зберігаємо
            } catch (SQLException e) {
                throw new RailwayTransportationException(e.getMessage());
            }
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для оновлення плану (зачіпає рухомий склад)
    public void updatePlanWithoutEmployee(TransportationPlanEntity plan)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            // вимикаємо авто коміт щоб, якщо що, відкатити зміни
            conn.setAutoCommit(false);
            try {
                // оновлюємо основні дані плану
                planRepo.update(conn, plan);

                // оновлюємо статус вантажного складу
                if (plan.getRollingStock() != null) {
                    if (plan.getStatus() == TransportationPlanStatus.IN_TRANSIT) {
                        // поїзд поїхав - в роботі
                        plan.getRollingStock().setStatus(RollingStockStatus.IN_USE);
                        stockRepo.update(conn, plan.getRollingStock());
                    }
                    else if (plan.getStatus() == TransportationPlanStatus.COMPLETED) {
                        // поїзд приїхав - вільний
                        plan.getRollingStock().setStatus(RollingStockStatus.AVAILABLE);
                        stockRepo.update(conn, plan.getRollingStock());
                    }
                }

                conn.commit(); // зберігаємо зміни
            } catch (SQLException e) {
                throw new RailwayTransportationException(e.getMessage());
            }
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання операторів плану
    public List<TransportationPlanEntity> getOperatorPlans(int employeeId)
            throws RailwayTransportationException {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return planRepo.getPlansForEmployee(conn, employeeId);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
