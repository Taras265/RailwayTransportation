package railwaytransportation.railwaytransportation.manager;

import railwaytransportation.railwaytransportation.DatabaseConnector;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.ContractStatus;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.repInterface.IContractRepository;
import railwaytransportation.railwaytransportation.repInterface.ITransportationPlanRepository;
import railwaytransportation.railwaytransportation.repository.ContractRepository;
import railwaytransportation.railwaytransportation.repository.TransportationPlanRepository;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ContractManager {
    private final IContractRepository contractRepo;
    private final ITransportationPlanRepository planRepo;

    // конструктор за замовчуванням для роботи програми
    public ContractManager() {
        this.contractRepo = new ContractRepository();
        this.planRepo = new TransportationPlanRepository();
    }

    // конструктор для тестів
    public ContractManager(IContractRepository contractRepo, ITransportationPlanRepository planRepo) {
        this.contractRepo = contractRepo;
        this.planRepo = planRepo;
    }

    // метод для отримання всіх контрактів
    public List<ContractEntity> getAllContracts()
            throws RailwayTransportationException  {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return contractRepo.getAll(conn);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для фільтрації контрактів (приймає об'єкт сутність
    // якщо поле заповнене - проводимо фільтрацію за цим полем за заданими даними
    // не заповнене - не проводимо фільтрацію за цим полем
    public List<ContractEntity> getFilteredContracts(ContractEntity filter)
            throws RailwayTransportationException  {
        try (Connection conn = DatabaseConnector.createConnection()) {
            return contractRepo.getFiltered(conn, filter);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для додавання контракту (автоматично додається також план)
    public ContractEntity addContract(ContractEntity contract, TransportationPlanEntity plan)
            throws RailwayTransportationException  {
        try (Connection conn = DatabaseConnector.createConnection()) {
            // вимикаємо авто коміт, щоб, якщо що, відкатити зміни
            conn.setAutoCommit(false);

            try {
                // спочатку створюємо контракт
                ContractEntity savedContract = contractRepo.add(conn, contract);

                // годуємо почву для додавання плану
                if (plan.getContract() == null) {
                    plan.setContract(savedContract); // Просто передаємо весь збережений об'єкт
                } else {
                    plan.getContract().setId(savedContract.getId());
                }
                plan.setStatus(TransportationPlanStatus.DRAFT);

                // зберігаємо план
                planRepo.add(conn, plan);

                // якщо все заразд - зберігаємо зміни
                conn.commit();
                return savedContract;

            } catch (SQLException e) {
                // щось пішло не так - відкатуємось
                conn.rollback();
                throw new RailwayTransportationException(e.getMessage());
            }
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для редагування контракту
    public void updateContract(ContractEntity contract)
            throws RailwayTransportationException  {
        try (Connection conn = DatabaseConnector.createConnection()) {
            contractRepo.update(conn, contract);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }

    // метод для отримання активних користувачів
    public List<ContractEntity> getActiveContracts()
            throws RailwayTransportationException  {
        try (Connection conn = DatabaseConnector.createConnection()) {
            ContractEntity filter = new ContractEntity();
            filter.setStatus(ContractStatus.ACTIVE);
            return contractRepo.getFiltered(conn, filter);
        } catch (SQLException e) {
            throw new RailwayTransportationException(e.getMessage());
        }
    }
}
