package railwaytransportation.railwaytransportation.manager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.repositoryFake.FakeStationRepository;

import java.sql.Connection;

import static org.junit.jupiter.api.Assertions.*;


class StationManagerAddStationTest {

    private StationManager manager;
    private FakeStationRepository fakeRepo;

    @BeforeEach
    void setUp() {
        fakeRepo = new FakeStationRepository();
        manager = new StationManager(fakeRepo);
    }

    @Test
    void test1() throws RailwayTransportationException { // шлях 1
        StationEntity station = new StationEntity();
        station.setName("Центральний вокзал");
        station.setCity("Київ");
        station.setCountry("Україна");

        StationEntity result = manager.addStation(station);

        assertNotNull(result, "Об'єкт не повинен бути null після збереження");
        assertNotNull(result.getId(), "Збереженій станції повинен бути присвоєний ID");
        assertEquals(1, result.getId(), "Перший ID у фейковому репозиторії має бути 1");

        assertEquals(1, manager.getAllStations().size(), "У репозиторії має бути рівно 1 запис");
        assertEquals("Центральний вокзал", manager.getAllStations().get(0).getName());
    }

    @Test
    void test2() { // шлях 2
        FakeStationRepository breakingRepo = new FakeStationRepository() {
            @Override
            public StationEntity add(Connection conn, StationEntity entity)
                    throws RailwayTransportationException {
                throw new RailwayTransportationException("Database connection error");
            }
        };

        StationManager faultManager = new StationManager(breakingRepo);
        StationEntity station = new StationEntity();
        station.setName("Помилкова станція");

        assertThrows(RailwayTransportationException.class, () -> {
            faultManager.addStation(station);
        }, "Метод має прокинути виключення при помилці запиту");
    }
}