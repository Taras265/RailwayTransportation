package railwaytransportation.railwaytransportation.entity;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;

import java.util.Date;
import java.util.List;

public class TransportationPlanEntity {
    private int id; // id
    private ContractEntity contract; // зв'язок з контрактом
    private TransportationPlanStatus status; // статус
    private Date departureDate; // дата виїзду (початку виконання перевезення)
    private Date arrivalDate; // дата приїзду (кінця виконання перевезення)
    private StationEntity departureStation; // зв'язок з станцією (звідки їдемо)
    private StationEntity destinationStation; // зв'язок з станцією (куди їдемо)
    private RollingStockEntity rollingStock; // вантажний склад
    private List<EmployeeEntity> employees; // зв'язок багато до багатьох з робітниками

    // конструктор
    public TransportationPlanEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public ContractEntity getContract() { return contract; }
    public void setContract(ContractEntity contract) { this.contract = contract; }

    public TransportationPlanStatus getStatus() { return status; }
    public void setStatus(TransportationPlanStatus status) { this.status = status; }

    public Date getDepartureDate() { return departureDate; }
    public void setDepartureDate(Date departureDate) { this.departureDate = departureDate; }

    public Date getArrivalDate() { return arrivalDate; }
    public void setArrivalDate(Date arrivalDate) { this.arrivalDate = arrivalDate; }

    public StationEntity getDepartureStation() { return departureStation; }
    public void setDepartureStation(StationEntity departureStation) { this.departureStation = departureStation; }

    public StationEntity getDestinationStation() { return destinationStation; }
    public void setDestinationStation(StationEntity destinationStation) { this.destinationStation = destinationStation; }

    public List<EmployeeEntity> getEmployees() { return employees; }
    public void setEmployees(List<EmployeeEntity> employees) { this.employees = employees; }

    public RollingStockEntity getRollingStock() { return rollingStock; }
    public void setRollingStock(RollingStockEntity rollingStock) { this.rollingStock = rollingStock; }

    // відображення у текстовому вигляді об'єкта
    public String toString() {
        String contractId = (this.contract != null) ? String.valueOf(this.contract.getId()) : "Н/Д";
        return "План №" + this.id +  " контракту №" + contractId;
    }
}
