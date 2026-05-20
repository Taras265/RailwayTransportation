package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.repositoryFake.FakeAnalystRepository;

import java.sql.Connection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AnalystManagerTest {

    private static AnalystManager manager;
    private static FakeAnalystRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeAnalystRepository();
        manager = new AnalystManager(fakeRepo);
    }

    @Test
    @DisplayName("Тест глобального фінансового звіту")
    void testGetGlobalFinancials() throws RailwayTransportationException {
        Map<String, Double> financials = manager.getGlobalFinancials();

        assertNotNull(financials);
        assertEquals(100000.0, financials.get("totalIncome"));
        assertEquals(35000.0, financials.get("totalWaste"));
        assertEquals(65000.0, financials.get("totalProfit"));
    }

    @Test
    @DisplayName("Тест рейтингу найкращих працівників")
    void testGetTopEmployees() throws RailwayTransportationException {
        Map<String, Integer> top = manager.getTopEmployees();

        assertNotNull(top);
        assertFalse(top.isEmpty());
        assertTrue(top.containsKey("Олександр Коваленко"));
        assertEquals(45, top.get("Олександр Коваленко"));
    }

    @Test
    @DisplayName("Тест статистики популярності станцій")
    void testGetStationStats() throws RailwayTransportationException {
        Map<String, String> stats = manager.getStationStats();

        assertNotNull(stats);
        assertEquals("Київ-Пасажирський (Київ)", stats.get("popularFrom"));
        assertEquals("Львів-Головний (Львів)", stats.get("popularTo"));
    }

    @Test
    @DisplayName("Тест отримання звіту про ризики")
    void testGetGeneralRiskReport() throws RailwayTransportationException {
        List<Map<String, String>> risks = manager.getGeneralRiskReport();

        assertNotNull(risks);
        assertFalse(risks.isEmpty());

        // Перевірка структури першого знайденого ризику
        Map<String, String> firstRisk = risks.get(0);
        assertTrue(firstRisk.containsKey("object"));
        assertTrue(firstRisk.containsKey("risk"));
    }

    @Test
    @DisplayName("Тест статистики рухомого складу")
    void testGetTrainStats() throws RailwayTransportationException {
        Map<String, Integer> stats = manager.getTrainStats();

        assertNotNull(stats);
        assertEquals(15, stats.get("ACTIVE"));
        assertEquals(3, stats.get("REPAIR"));
    }

    @Test
    @DisplayName("Тест обробки помилки бази даних")
    void testDatabaseErrorHandling() {
        // Створюємо репозиторій, який завжди видає помилку
        FakeAnalystRepository breakingRepo = new FakeAnalystRepository() {
            @Override
            public Map<String, Double> getGlobalFinancials(Connection conn) throws RailwayTransportationException {
                throw new RailwayTransportationException("Database connection lost");
            }
        };

        AnalystManager faultManager = new AnalystManager(breakingRepo);

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.getGlobalFinancials();
        }, "Менеджер повинен перекидати помилку репозиторію далі");
    }
}