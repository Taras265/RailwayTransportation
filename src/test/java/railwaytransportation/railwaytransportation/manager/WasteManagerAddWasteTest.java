package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.entity.WasteEntity;
import railwaytransportation.railwaytransportation.enums.WasteType;
import railwaytransportation.railwaytransportation.repositoryFake.FakeWasteRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class WasteManagerAddWasteTest {

    private WasteManager manager;
    private FakeWasteRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeWasteRepository();
        manager = new WasteManager(fakeRepo);
    }

    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        WasteEntity waste = new WasteEntity();
        waste.setWasteType(WasteType.FUEL);
        waste.setAmount(150.5);

        TransportationPlanEntity plan = new TransportationPlanEntity();
        plan.setId(10);
        waste.setTransportationPlan(plan);

        WasteEntity result = manager.addWaste(waste);

        assertNotNull(result, "Об'єкт не повинен бути null після збереження");
        assertNotNull(result.getId(), "Збереженій витраті повинен бути присвоєний ID");
        assertEquals(1, result.getId(), "Перший ID у фейковому репозиторії має бути 1");
        assertEquals(150.5, result.getAmount(), "Сума витрати має відповідати вхідним даним");
    }

    @Test
    void test2() { // шлях 2
        FakeWasteRepository breakingRepo = new FakeWasteRepository() {
            @Override
            public WasteEntity add(Connection conn, WasteEntity entity)
                    throws RailwayTransportationException {
                throw new RailwayTransportationException("Database connection error during INSERT");
            }
        };

        WasteManager faultManager = new WasteManager(breakingRepo);
        WasteEntity waste = new WasteEntity();

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addWaste(waste);
        }, "Метод має прокинути виключення при помилці запиту");
    }
}