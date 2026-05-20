package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.*;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.repositoryFake.FakeStationRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class StationManagerTest {

    private StationManager manager;
    private FakeStationRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeStationRepository();
        manager = new StationManager(fakeRepo);
    }

    @Test
    @Order(1)
    @DisplayName("Перевірка ініціалізації та початкового стану")
    void testInitialState() throws RailwayTransportationException {
        List<StationEntity> stations = manager.getAllStations();

        assertNotNull(stations);
        assertTrue(stations.isEmpty());
    }

    @Test
    @Order(2)
    @DisplayName("Перевірка додавання нової станції")
    void testAddStation() throws RailwayTransportationException {
        StationEntity station = new StationEntity();
        station.setName("Київ-Пасажирський");
        station.setCity("Київ");
        station.setCountry("Україна");

        StationEntity savedStation = manager.addStation(station);

        assertNotNull(savedStation.getId());
        assertEquals(1, manager.getAllStations().size());
    }

    @Test
    @Order(3)
    @DisplayName("Перевірка пошуку станції за назвою")
    void testSearchStations() throws RailwayTransportationException {
        StationEntity s1 = new StationEntity();
        s1.setName("Львів-Головний");
        manager.addStation(s1);

        List<StationEntity> result = manager.searchStations("львів");

        assertEquals(1, result.size());
        assertTrue(result.get(0).getName().contains("Львів"));
    }

    @Test
    @Order(4)
    @DisplayName("Перевірка модифікації та оновлення даних")
    void testUpdateStation() throws RailwayTransportationException {
        StationEntity station = new StationEntity();
        station.setName("Дніпро-Головний");
        StationEntity saved = manager.addStation(station);

        saved.setName("Дніпро-Центральний");
        manager.updateStation(saved);

        StationEntity updated = manager.getAllStations().get(0);
        assertEquals("Дніпро-Центральний", updated.getName());
    }

    @Test
    @Order(5)
    @DisplayName("Перевірка пошуку станцій без активності")
    void testStationsWithNoActivity() throws RailwayTransportationException {
        StationEntity station = new StationEntity();
        station.setName("Полтава-Київська");
        manager.addStation(station);

        List<StationEntity> noDepartures = manager.getStationsWithNoDepartures();
        List<StationEntity> noArrivals = manager.getStationsWithNoArrivals();

        assertFalse(noDepartures.isEmpty());
        assertFalse(noArrivals.isEmpty());
    }

    @Test
    @Order(6)
    @DisplayName("Перевірка видалення станції")
    void testDeleteStation() throws RailwayTransportationException {
        StationEntity station = new StationEntity();
        station.setName("Харків-Пасажирський");
        StationEntity saved = manager.addStation(station);

        manager.deleteStation(saved.getId());

        assertTrue(manager.getAllStations().isEmpty());
    }
}