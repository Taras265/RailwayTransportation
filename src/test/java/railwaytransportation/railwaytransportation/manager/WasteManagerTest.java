package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.entity.WasteEntity;
import railwaytransportation.railwaytransportation.enums.WasteType;
import railwaytransportation.railwaytransportation.repositoryFake.FakeWasteRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WasteManagerTest {

    private WasteManager manager;
    private FakeWasteRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeWasteRepository();
        manager = new WasteManager(fakeRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка ініціалізації та початкового стану")
    void testInitialState() {
        List<WasteEntity> wastes = manager.getFilteredWastes(null);

        assertNotNull(wastes, "Список не повинен бути null");
        assertTrue(wastes.isEmpty(), "Початковий список витрат має бути порожнім");
    }

    @Test
    @Order(2)
    @DisplayName("Перевірка додавання нової витрати")
    void testAddWaste() {
        WasteEntity waste = new WasteEntity();
        waste.setWasteType(WasteType.FUEL);
        waste.setAmount(500.0);

        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setId(1);
        waste.setTransportationPlan(plan);

        WasteEntity savedWaste = manager.addWaste(waste);

        assertNotNull(savedWaste.getId(), "Збереженій витраті має бути присвоєно ID");
        assertEquals(1, manager.getFilteredWastes(null).size(),
                "Кількість витрат у системі має дорівнювати 1");
    }

    @Test
    @Order(3)
    @DisplayName("Перевірка фільтрації витрат за типом")
    void testFilterByType() {
        WasteEntity w1 = new WasteEntity();
        w1.setWasteType(WasteType.FUEL);
        manager.addWaste(w1);

        WasteEntity w2 = new WasteEntity();
        w2.setWasteType(WasteType.SALARY);
        manager.addWaste(w2);

        WasteEntity filter = new WasteEntity();
        filter.setWasteType(WasteType.FUEL);

        List<WasteEntity> result = manager.getFilteredWastes(filter);

        assertEquals(1, result.size(), "Має бути знайдено лише 1 запис");
        assertEquals(WasteType.FUEL, result.get(0).getWasteType(),
                "Тип знайденої витрати має бути FUEL");
    }

    @Test
    @Order(4)
    @DisplayName("Перевірка фільтрації за планом транспортування")
    void testFilterByPlan() {
        TransportationPlanEntity plan5 = new TransportationPlanEntity();
        plan5.setId(5);

        WasteEntity waste = new WasteEntity();
        waste.setTransportationPlan(plan5);
        manager.addWaste(waste);

        WasteEntity filter = new WasteEntity();
        filter.setTransportationPlan(plan5);

        List<WasteEntity> result = manager.getFilteredWastes(filter);

        assertFalse(result.isEmpty(), "Список не має бути порожнім");
        assertEquals(5, result.get(0).getTransportationPlan().getId(),
                "ID плану має збігатися з фільтром");
    }

    @Test
    @Order(5)
    @DisplayName("Перевірка модифікації та оновлення даних")
    void testUpdateWaste() {
        WasteEntity waste = new WasteEntity();
        waste.setAmount(1000.0);
        WasteEntity saved = manager.addWaste(waste);

        saved.setAmount(1250.0);
        manager.updateWaste(saved);

        List<WasteEntity> allWastes = manager.getFilteredWastes(null);
        assertEquals(1250.0, allWastes.get(0).getAmount(), "Сума витрати має бути оновлена");
    }
}