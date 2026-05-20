package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.repositoryFake.FakeRollingStockRepository;
import railwaytransportation.railwaytransportation.repositoryFake.FakeStationRepository;
import railwaytransportation.railwaytransportation.repositoryFake.FakeTransportationPlanRepository;

import java.sql.Connection;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransportationPlanManagerUpdatePlanTest {

    private TransportationPlanManager manager;
    private FakeTransportationPlanRepository fakePlanRepo;
    private FakeRollingStockRepository fakeStockRepo;

    @BeforeEach
    void setUp() throws RailwayTransportationException {
        fakePlanRepo = new FakeTransportationPlanRepository();
        fakeStockRepo = new FakeRollingStockRepository();
        manager = new TransportationPlanManager(fakePlanRepo, fakeStockRepo);
    }

    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan = fakePlanRepo.add(null, plan);

        fakePlanRepo.addEmployeeToPlan(null, plan.getId(), 99);

        manager.updatePlan(plan, null);

        assertEquals(0, fakePlanRepo.getEmployeesForPlan(null, plan.getId()).size(),
                "Список працівників має бути порожнім після оновлення з параметром null");
    }

    @Test
    void test2() throws RailwayTransportationException { // шлях 2
        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan = fakePlanRepo.add(null, plan);
        List<Integer> newEmployeeIds = Arrays.asList(10, 20);

        manager.updatePlan(plan, newEmployeeIds);

        var employees = fakePlanRepo.getEmployeesForPlan(null, plan.getId());
        assertEquals(2, employees.size(), "Має бути додано рівно 2 працівника");
        assertEquals(10, employees.get(0).getId());
        assertEquals(20, employees.get(1).getId());
    }

    @Test
    void test3() throws RailwayTransportationException { // шлях 3
        FakeTransportationPlanRepository breakingRepo = new FakeTransportationPlanRepository() {
            @Override
            public void update(Connection conn, TransportationPlanEntity plan) throws RailwayTransportationException {
                throw new RailwayTransportationException("SQL Error Internal");
            }
        };

        TransportationPlanManager faultManager = new TransportationPlanManager(breakingRepo, fakeStockRepo);
        TransportationPlanEntity plan = new TransportationPlanEntity();

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.updatePlan(plan, Arrays.asList(1));
        }, "Має бути прокинута помилка внутрішнього блоку try-catch");
    }

    @Test
    void test4() { // шлях 4
        FakeTransportationPlanRepository breakingRepo = new FakeTransportationPlanRepository() {
            @Override
            public void update(Connection conn, TransportationPlanEntity plan) throws RailwayTransportationException {
                throw new RailwayTransportationException("Database connection error");
            }
        };

        TransportationPlanManager faultManager = new TransportationPlanManager(breakingRepo, fakeStockRepo);
        TransportationPlanEntity plan = new TransportationPlanEntity();

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.updatePlan(plan, Arrays.asList(1));
        }, "Метод має прокинути виключення при помилці запиту");
    }
}