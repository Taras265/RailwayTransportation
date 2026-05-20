package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.ContractStatus;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.repositoryFake.FakeContractRepository;
import railwaytransportation.railwaytransportation.repositoryFake.FakeTransportationPlanRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class) // Щоб тести йшли по черзі, як у сценарії
public class ContractManagerTest {

    private static ContractManager manager;
    private static FakeContractRepository fakeContractRepo;
    private static FakeTransportationPlanRepository fakePlanRepo;

    @BeforeAll
    static void init() {
        fakeContractRepo = new FakeContractRepository();
        fakePlanRepo = new FakeTransportationPlanRepository();
        manager = new ContractManager(fakeContractRepo, fakePlanRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка початкового стану")
    void testInitialState() throws RailwayTransportationException {
        List<ContractEntity> all = manager.getAllContracts();
        assertNotNull(all);
        assertTrue(all.isEmpty(), "На початку роботи база має бути порожньою");
    }

    @Test
    @Order(2)
    @DisplayName("Додавання контракту з планом")
    void testAddContractWithPlan() throws RailwayTransportationException {
        ContractEntity newContract = new ContractEntity();
        newContract.setWeight(500.0);
        newContract.setStatus(ContractStatus.ACTIVE);
        TransportationPlanEntity newPlan = new TransportationPlanEntity();

        int countBefore = manager.getAllContracts().size();
        ContractEntity result = manager.addContract(newContract, newPlan);

        assertNotNull(result, "Збережений контракт має повертатися");
        assertEquals(countBefore + 1, manager.getAllContracts().size(), "Кількість контрактів має збільшитися");
        assertEquals(TransportationPlanStatus.DRAFT, newPlan.getStatus(), "Статус плану має змінитися на DRAFT");
        assertEquals(result.getId(), newPlan.getContract().getId(), "План має бути прив'язаний до контракту");
    }

    @Test
    @Order(3)
    @DisplayName("Фільтрація активних контрактів")
    void testGetActiveContracts() throws RailwayTransportationException {
        List<ContractEntity> active = manager.getActiveContracts();

        assertNotNull(active);
        for (ContractEntity c : active) {
            assertEquals(ContractStatus.ACTIVE, c.getStatus(), "У списку мають бути лише активні контракти");
        }
    }

    @Test
    @Order(4)
    @DisplayName("Оновлення контракту")
    void testUpdateContract() throws RailwayTransportationException {
        ContractEntity toUpdate = manager.getAllContracts().get(0);
        double newWeight = 999.9;
        toUpdate.setWeight(newWeight);

        manager.updateContract(toUpdate);

        ContractEntity updated = manager.getAllContracts().get(0);
        assertEquals(newWeight, updated.getWeight(), "Вага контракту має бути оновлена в репозиторії");
    }
}