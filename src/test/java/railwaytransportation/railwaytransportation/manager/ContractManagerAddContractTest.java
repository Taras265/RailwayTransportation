package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.repositoryFake.FakeContractRepository;
import railwaytransportation.railwaytransportation.repositoryFake.FakeTransportationPlanRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class ContractManagerAddContractTest {
    private FakeContractRepository fakeContractRepo;
    private FakeTransportationPlanRepository fakePlanRepo;
    private ContractManager manager;

    @BeforeEach
    void setUp() { // попереднє налаштування
        fakeContractRepo = new FakeContractRepository();
        fakePlanRepo = new FakeTransportationPlanRepository();
        manager = new ContractManager(fakeContractRepo, fakePlanRepo);
    }

    // тест 1. plan.contract=null
    @Test
    void test1() throws Exception {
        ContractEntity contract = new ContractEntity();
        TransportationPlanEntity plan = new TransportationPlanEntity();

        // Виклик методу з null планом
        ContractEntity result = manager.addContract(contract, plan);

        assertNotNull(result);
        assertEquals(1, result.getId());
        assertEquals(1, fakeContractRepo.count(), "Контракт має бути збережений у базі");
    }

    // тест 2. plan.contract=new ContractEntity()
    @Test
    void test2() throws Exception {
        ContractEntity contract = new ContractEntity();
        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setContract(new ContractEntity());

        ContractEntity result = manager.addContract(contract, plan);

        assertNotNull(result);
        assertEquals(TransportationPlanStatus.DRAFT, plan.getStatus(), "Статус плану має бути DRAFT");
        assertEquals(result.getId(), plan.getContract().getId(), "План має бути прив'язаний до нового контракту");
    }

    // тест 3. Помилка у запиті до бази даних
    @Test
    void test3() {
        // імітуємо збій
        var breakingRepo = new FakeContractRepository() {
            @Override
            public ContractEntity add(Connection conn, ContractEntity c) throws RailwayTransportationException {
                throw new RailwayTransportationException("SQL Error: Insert failed");
            }
        };

        ContractManager faultManager = new ContractManager(breakingRepo, fakePlanRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addContract(new ContractEntity(), new TransportationPlanEntity());
        }, "Метод має прокинути виключення при помилці запиту");
    }

    // тест 4. Помилка з’єднання
    @Test
    void test4() {
        // імітуємо критичний збій на самому початку
        var connectionErrorRepo = new FakeContractRepository() {
            @Override
            public ContractEntity add(Connection conn, ContractEntity c) throws RailwayTransportationException {
                throw new RailwayTransportationException("Connection lost");
            }
        };

        ContractManager faultManager = new ContractManager(connectionErrorRepo, fakePlanRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addContract(new ContractEntity(), new TransportationPlanEntity());
        });
    }
}