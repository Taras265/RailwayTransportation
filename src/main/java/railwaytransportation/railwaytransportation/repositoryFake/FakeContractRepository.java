package railwaytransportation.railwaytransportation.repositoryFake;

import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.repInterface.IContractRepository;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class FakeContractRepository implements IContractRepository {
    // "база даних" у пам'яті
    private final List<ContractEntity> contracts = new ArrayList<>();
    private int idCounter = 1;

    @Override
    public ContractEntity add(Connection conn, ContractEntity contract) throws RailwayTransportationException {
        // імітуємо генерацію ID базою даних
        contract.setId(idCounter++);
        contracts.add(contract);
        return contract;
    }

    @Override
    public void update(Connection conn, ContractEntity contract) throws RailwayTransportationException {
        // шукаємо існуючий контракт за ID та оновлюємо його
        for (int i = 0; i < contracts.size(); i++) {
            if (contracts.get(i).getId() == contract.getId()) {
                contracts.set(i, contract);
                return;
            }
        }
        throw new RailwayTransportationException("Контракт з ID " + contract.getId() + " не знайдено для оновлення.");
    }

    @Override
    public List<ContractEntity> getAll(Connection conn) throws RailwayTransportationException {
        return new ArrayList<>(contracts);
    }

    @Override
    public List<ContractEntity> getFiltered(Connection conn, ContractEntity filter) throws RailwayTransportationException {
        if (filter == null) return getAll(conn);

        // проста фільтрація за допомогою Stream API
        return contracts.stream()
                .filter(c -> filter.getStatus() == null || c.getStatus() == filter.getStatus())
                .filter(c -> filter.getCargoType() == null || c.getCargoType() == filter.getCargoType())
                .filter(c -> filter.getClient() == null || (c.getClient() != null && c.getClient().getId() == filter.getClient().getId()))
                .collect(Collectors.toList());
    }

    // метод спеціально для тестів, щоб перевірити кількість записів
    public int count() {
        return contracts.size();
    }
}