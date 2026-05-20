package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.RollingStockType;
import railwaytransportation.railwaytransportation.repositoryFake.FakeRollingStockRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RollingStockManagerTest {

    private RollingStockManager manager;
    private FakeRollingStockRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeRollingStockRepository();
        manager = new RollingStockManager(fakeRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка початкового стану: список порожній")
    void testInitialState() throws RailwayTransportationException {
        List<RollingStockEntity> stocks = manager.getAllStocks();
        assertNotNull(stocks);
        assertTrue(stocks.isEmpty(), "Початковий список має бути порожнім");
    }

    @Test
    @Order(2)
    @DisplayName("Перевірка додавання нового рухомого складу (addStock)")
    void testAddStock() throws RailwayTransportationException {
        RollingStockEntity stock = new RollingStockEntity();
        stock.setType(RollingStockType.TANK_WAGON);
        stock.setWeightCapacity(60.0);
        stock.setVolumeCapacity(50.0);
        stock.setManufactureYear(2021);
        stock.setStatus(RollingStockStatus.IN_USE);

        RollingStockEntity saved = manager.addStock(stock);

        assertNotNull(saved.getId(), "Об'єкту має бути присвоєно ID");
        assertEquals(1, manager.getAllStocks().size(), "Кількість складів має збільшитись на 1");
        assertEquals(RollingStockType.TANK_WAGON, saved.getType());
    }

    @Test
    @Order(3)
    @DisplayName("Перевірка фільтрації за типом та статусом")
    void testFiltering() throws RailwayTransportationException {
        RollingStockEntity s1 = new RollingStockEntity();
        s1.setType(RollingStockType.PLATFORM);
        s1.setStatus(RollingStockStatus.IN_USE);
        manager.addStock(s1);

        RollingStockEntity s2 = new RollingStockEntity();
        s2.setType(RollingStockType.REFRIGERATOR);
        s2.setStatus(RollingStockStatus.REPAIR);
        manager.addStock(s2);

        RollingStockEntity filter = new RollingStockEntity();
        filter.setType(RollingStockType.PLATFORM);
        List<RollingStockEntity> filtered = manager.getFilteredStocks(filter);

        assertEquals(1, filtered.size());
        assertEquals(RollingStockType.PLATFORM, filtered.get(0).getType());
    }

    @Test
    @Order(4)
    @DisplayName("Перевірка модифікації даних (updateStock)")
    void testUpdateStock() throws RailwayTransportationException {
        RollingStockEntity stock = new RollingStockEntity();
        stock.setType(RollingStockType.OPEN_WAGON);
        stock.setStatus(RollingStockStatus.IN_USE);
        RollingStockEntity saved = manager.addStock(stock);

        saved.setStatus(RollingStockStatus.REPAIR);
        manager.updateStock(saved);

        RollingStockEntity updated = manager.getAllStocks().get(0);
        assertEquals(RollingStockStatus.REPAIR, updated.getStatus(), "Статус має бути оновлено");
    }

    @Test
    @Order(5)
    @DisplayName("Перевірка пошуку найбільш потужних одиниць у ремонті")
    void testMostPowerfulInRepair() throws RailwayTransportationException {
        RollingStockEntity s1 = new RollingStockEntity();
        s1.setType(RollingStockType.COVERED_WAGON);
        s1.setStatus(RollingStockStatus.REPAIR);
        s1.setWeightCapacity(50.0);
        manager.addStock(s1);

        RollingStockEntity s2 = new RollingStockEntity();
        s2.setType(RollingStockType.TANK_WAGON);
        s2.setStatus(RollingStockStatus.REPAIR);
        s2.setWeightCapacity(80.0);
        manager.addStock(s2);

        RollingStockEntity s3 = new RollingStockEntity();
        s3.setType(RollingStockType.PLATFORM);
        s3.setStatus(RollingStockStatus.IN_USE);
        s3.setWeightCapacity(100.0);
        manager.addStock(s3);

        List<RollingStockEntity> powerful = manager.getMostPowerfulTrainsInRepair();

        assertEquals(1, powerful.size());
        assertEquals(80.0, powerful.get(0).getWeightCapacity(), "Має бути обрано склад з 80т");
    }

    @Test
    @Order(6)
    @DisplayName("Перевірка видалення складу (deleteStock)")
    void testDeleteStock() throws RailwayTransportationException {
        RollingStockEntity stock = new RollingStockEntity();
        stock.setType(RollingStockType.TANK_WAGON);
        stock.setStatus(RollingStockStatus.IN_USE);
        RollingStockEntity saved = manager.addStock(stock);

        int id = saved.getId();
        manager.deleteStock(id);

        assertTrue(manager.getAllStocks().isEmpty(), "Після видалення список має бути порожнім");
    }
}