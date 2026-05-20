package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.RollingStockType;
import railwaytransportation.railwaytransportation.repositoryFake.FakeRollingStockRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;

class RollingStockManagerAddStockTest {

    private RollingStockManager manager;
    private FakeRollingStockRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeRollingStockRepository();
        manager = new RollingStockManager(fakeRepo);
    }

    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        // Підготовка вхідних даних
        RollingStockEntity stock = new RollingStockEntity();
        stock.setType(RollingStockType.PLATFORM);
        stock.setWeightCapacity(60.5);
        stock.setVolumeCapacity(80.0);
        stock.setManufactureYear(2022);
        stock.setStatus(RollingStockStatus.IN_USE);

        RollingStockEntity result = manager.addStock(stock);

        assertNotNull(result, "Об'єкт не повинен бути null після збереження");
        assertNotNull(result.getId(), "Збереженому складу повинен бути присвоєний ID");
        assertEquals(1, result.getId(), "Перший ID у фейковому репозиторії має бути 1");

        assertEquals(1, manager.getAllStocks().size(), "У репозиторії має бути рівно 1 запис");
    }

    @Test
    void test2() { // шлях 2
        FakeRollingStockRepository breakingRepo = new FakeRollingStockRepository() {
            @Override
            public RollingStockEntity add(Connection conn, RollingStockEntity entity)
                    throws RailwayTransportationException {
                throw new RailwayTransportationException("Database connection error");
            }
        };

        RollingStockManager faultManager = new RollingStockManager(breakingRepo);
        RollingStockEntity stock = new RollingStockEntity();

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addStock(stock);
        }, "Метод має прокинути виключення при помилці запиту");
    }
}