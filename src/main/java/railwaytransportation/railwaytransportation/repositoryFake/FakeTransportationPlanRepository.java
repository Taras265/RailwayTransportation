package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.repInterface.ITransportationPlanRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class FakeTransportationPlanRepository implements ITransportationPlanRepository {

    private final List<TransportationPlanEntity> plans = new ArrayList<>();
    // Імітація проміжної таблиці для зв'язку багато-до-багатьох (PlanId -> List of Employees)
    private final Map<Integer, List<EmployeeEntity>> planEmployees = new HashMap<>();
    private int idCounter = 1;

    @Override
    public TransportationPlanEntity add(Connection conn, TransportationPlanEntity plan) throws RailwayTransportationException {
        plan.setId(idCounter++);
        plans.add(plan);
        return plan;
    }

    @Override
    public void update(Connection conn, TransportationPlanEntity plan) throws RailwayTransportationException {
        for (int i = 0; i < plans.size(); i++) {
            if (plans.get(i).getId() == plan.getId()) {
                plans.set(i, plan);
                return;
            }
        }
        throw new RailwayTransportationException("План з ID " + plan.getId() + " не знайдено.");
    }

    @Override
    public List<TransportationPlanEntity> getFiltered(Connection conn, TransportationPlanEntity filter) throws RailwayTransportationException {
        if (filter == null) return new ArrayList<>(plans);

        return plans.stream()
                .filter(p -> filter.getStatus() == null || p.getStatus() == filter.getStatus())
                .filter(p -> filter.getContract() == null ||
                        (p.getContract() != null && p.getContract().getId() == filter.getContract().getId()))
                .collect(Collectors.toList());
    }

    @Override
    public List<EmployeeEntity> getEmployeesForPlan(Connection conn, int planId) throws RailwayTransportationException {
        return planEmployees.getOrDefault(planId, new ArrayList<>());
    }

    @Override
    public void addEmployeeToPlan(Connection conn, int planId, int employeeId) throws RailwayTransportationException {
        // У фейку ми припускаємо, що об'єкт Employee десь існує,
        // або просто створюємо пусту сутність для імітації зв'язку
        List<EmployeeEntity> employees = planEmployees.computeIfAbsent(planId, k -> new ArrayList<>());
        EmployeeEntity e = new EmployeeEntity();
        e.setId(employeeId);
        employees.add(e);
    }

    @Override
    public void removeAllEmployeesFromPlan(Connection conn, int planId) throws RailwayTransportationException {
        planEmployees.remove(planId);
    }

    @Override
    public List<TransportationPlanEntity> getPlansForEmployee(Connection conn, int employeeId) throws RailwayTransportationException {
        // шукаємо всі ID планів, де є цей працівник
        List<Integer> planIds = planEmployees.entrySet().stream()
                .filter(entry -> entry.getValue().stream().anyMatch(e -> e.getId() == employeeId))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        return plans.stream()
                .filter(p -> planIds.contains(p.getId()))
                .collect(Collectors.toList());
    }
}

