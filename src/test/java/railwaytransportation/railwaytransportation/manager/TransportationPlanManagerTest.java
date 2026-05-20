package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.repositoryFake.FakeRollingStockRepository;
import railwaytransportation.railwaytransportation.repositoryFake.FakeTransportationPlanRepository;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransportationPlanManagerTest {

    private TransportationPlanManager manager;
    private FakeTransportationPlanRepository fakePlanRepo;
    private FakeRollingStockRepository fakeStockRepo;

    @BeforeEach
    void setUp() {
        fakePlanRepo = new FakeTransportationPlanRepository();
        fakeStockRepo = new FakeRollingStockRepository();
        manager = new TransportationPlanManager(fakePlanRepo, fakeStockRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка ініціалізації та початкового стану")
    void testInitialState() throws RailwayTransportationException {
        List<TransportationPlanEntity> plans = manager.getFilteredPlans(null);

        assertNotNull(plans, "Список не повинен бути null");
        assertTrue(plans.isEmpty(), "Початковий список планів має бути порожнім");
    }

    @Test
    @Order(2)
    @DisplayName("Перевірка додавання нового плану")
    void testAddPlan() throws RailwayTransportationException {
        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setStatus(TransportationPlanStatus.DRAFT);

        TransportationPlanEntity savedPlan = manager.addPlan(plan);

        assertNotNull(savedPlan.getId(), "Збереженому плану має бути присвоєно ID");
        assertEquals(1, manager.getFilteredPlans(null).size(),
                "Кількість планів у системі має бути 1");
    }

    @Test
    @Order(3)
    @DisplayName("Перевірка оновлення плану та працівників")
    void testUpdatePlanWithEmployees() throws RailwayTransportationException {
        TransportationPlanEntity plan = new TransportationPlanEntity();
        TransportationPlanEntity saved = manager.addPlan(plan);

        List<Integer> employeeIds = Arrays.asList(1, 2, 3);
        manager.updatePlan(saved, employeeIds);

        var planEmployees = fakePlanRepo.getEmployeesForPlan(null, saved.getId());
        assertEquals(3, planEmployees.size(), "Має бути додано 3 працівника");
        assertEquals(1, planEmployees.get(0).getId());
    }

    @Test
    @Order(4)
    @DisplayName("Перевірка оновлення статусу рухомого складу (IN_TRANSIT)")
    void testUpdateRollingStockStatusInTransit() throws RailwayTransportationException {
        // Підготовка: створюємо склад та план
        RollingStockEntity stock = new RollingStockEntity();
        stock.setStatus(RollingStockStatus.AVAILABLE);
        fakeStockRepo.add(null, stock);

        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setRollingStock(stock);
        plan.setStatus(TransportationPlanStatus.IN_TRANSIT);
        TransportationPlanEntity saved = manager.addPlan(plan);

        manager.updatePlanWithoutEmployee(saved);

        assertEquals(RollingStockStatus.IN_USE, saved.getRollingStock().getStatus(),
                "При відправленні плану склад має перейти у статус IN_USE");
    }

    @Test
    @Order(5)
    @DisplayName("Перевірка фільтрації планів за статусом")
    void testGetFilteredPlans() throws RailwayTransportationException {
        TransportationPlanEntity p1 = new TransportationPlanEntity();
        p1.setStatus(TransportationPlanStatus.DRAFT);
        manager.addPlan(p1);

        TransportationPlanEntity p2 = new TransportationPlanEntity();
        p2.setStatus(TransportationPlanStatus.COMPLETED);
        manager.addPlan(p2);

        TransportationPlanEntity filter = new TransportationPlanEntity();
        filter.setStatus(TransportationPlanStatus.COMPLETED);

        List<TransportationPlanEntity> result = manager.getFilteredPlans(filter);

        assertEquals(1, result.size());
        assertEquals(TransportationPlanStatus.COMPLETED, result.get(0).getStatus());
    }

    @Test
    @Order(6)
    @DisplayName("Перевірка отримання планів оператора")
    void testGetOperatorPlans() throws RailwayTransportationException {
        TransportationPlanEntity plan = new TransportationPlanEntity();
        TransportationPlanEntity saved = manager.addPlan(plan);

        int operatorId = 55;
        fakePlanRepo.addEmployeeToPlan(null, saved.getId(), operatorId);

        List<TransportationPlanEntity> operatorPlans = manager.getOperatorPlans(operatorId);

        assertFalse(operatorPlans.isEmpty(), "Список планів оператора не має бути порожнім");
        assertEquals(saved.getId(), operatorPlans.get(0).getId());
    }

    @Test
    @Order(7)
    @DisplayName("Перевірка цілісності даних (Rollback-подібна поведінка)")
    void testUpdatePlanFailure() throws RailwayTransportationException {
        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setId(999);
        assertThrows(RailwayTransportationException.class, () -> {
            manager.updatePlan(plan, Arrays.asList(1, 2));
        });
    }
}