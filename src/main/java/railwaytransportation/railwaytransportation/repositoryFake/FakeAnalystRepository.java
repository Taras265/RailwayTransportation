package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.repInterface.IAnalystRepository;

import java.sql.Connection;
import java.util.*;

public class FakeAnalystRepository implements IAnalystRepository {

    @Override
    public Map<String, Integer> getTopEmployees(Connection conn)
            throws RailwayTransportationException {
        // імітуємо впорядкований результат
        Map<String, Integer> top = new LinkedHashMap<>();
        top.put("Олександр Коваленко", 45);
        top.put("Марія Петренко", 38);
        top.put("Дмитро Сидорчук", 20);
        return top;
    }

    @Override
    public Map<String, Double> getGlobalFinancials(Connection conn)
            throws RailwayTransportationException {
        // імітуємо результат
        Map<String, Double> financials = new HashMap<>();
        double income = 100000.0;
        double waste = 35000.0;

        financials.put("totalIncome", income);
        financials.put("totalWaste", waste);
        financials.put("totalProfit", income - waste);
        return financials;
    }

    @Override
    public List<Map<String, Object>> getContractsFinancials(Connection conn)
            throws RailwayTransportationException {
        // імітуємо впорядкований результат
        List<Map<String, Object>> list = new ArrayList<>();

        // Контракт 1: прибутковий
        list.add(Map.of("id", 1, "income", 5000.0,
                "waste", 1200.0, "profit", 3800.0));

        // Контракт 2: збитковий (для тестування граничних випадків)
        list.add(Map.of("id", 2, "income", 1000.0,
                "waste", 1500.0, "profit", -500.0));

        return list;
    }

    @Override
    public Map<String, Integer> getRollingStockStats(Connection conn)
            throws RailwayTransportationException {
        // імітуємо результат
        Map<String, Integer> stats = new HashMap<>();
        stats.put("ACTIVE", 15);
        stats.put("REPAIR", 3);
        stats.put("IN_TRIP", 7);
        return stats;
    }

    @Override
    public Map<String, String> getPopularStations(Connection conn)
            throws RailwayTransportationException {
        Map<String, String> popular = new HashMap<>();
        // Імітуємо форматований рядок
        popular.put("popularFrom", "Київ-Пасажирський (Київ)");
        popular.put("popularTo", "Львів-Головний (Львів)");
        return popular;
    }

    @Override
    public List<Map<String, String>> getGeneralRiskReport(Connection conn)
            throws RailwayTransportationException {
        List<Map<String, String>> risks = new ArrayList<>();

        risks.add(Map.of("object", "Вагон-цистерна (№102)", "risk", "Техніка в ремонті"));
        risks.add(Map.of("object", "Олексій Іванов", "risk", "Вільний оператор (простій)"));
        risks.add(Map.of("object", "Станція Фастів", "risk", "Станція без прибуття"));

        return risks;
    }
}