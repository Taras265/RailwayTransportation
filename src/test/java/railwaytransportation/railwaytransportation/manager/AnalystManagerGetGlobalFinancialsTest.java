package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.repositoryFake.FakeAnalystRepository;

import java.sql.Connection;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnalystManagerGetGlobalFinancialsTest {
    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        FakeAnalystRepository fakeRepo = new FakeAnalystRepository();
        AnalystManager manager = new AnalystManager(fakeRepo);

        Map<String, Double> result = manager.getGlobalFinancials();

        assertNotNull(result, "Результат не має бути null");
        assertEquals(100000.0, result.get("totalIncome"), "Дохід має бути 100000.0");
        assertEquals(35000.0, result.get("totalWaste"), "Витрати мають бути 35000.0");
        assertEquals(65000.0, result.get("totalProfit"),
                "Прибуток має бути 65000.0 (100000 - 35000)");
    }

    @Test
    void test2() { // шлях 2
        FakeAnalystRepository breakingRepo = new FakeAnalystRepository() {
            @Override
            public Map<String, Double> getGlobalFinancials(Connection conn)
                    throws RailwayTransportationException {
                throw new RailwayTransportationException("SQL Error: Connection failed");
            }
        };
        AnalystManager manager = new AnalystManager(breakingRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            manager.getGlobalFinancials();
        }, "Метод має прокинути виключення при помилці запиту");
    }
}