package railwaytransportation.railwaytransportation.entity;
import railwaytransportation.railwaytransportation.enums.CargoType;
import railwaytransportation.railwaytransportation.enums.ContractStatus;

import java.util.Date;

public class ContractEntity {
    private int id; // id
    private double weight; // вага
    private double volume; // об'єм
    private CargoType cargoType; // тип вантажу
    private Date creationDate; // дата підписання контракту
    private Date deliveryDate; // дата доставки
    private ContractStatus status; // статус контракту (активний, виконаний, скасований)
    private double price; // ціна
    private ClientEntity client; // зв'язок з клієнтом

    // конструктор
    public ContractEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getWeight() { return weight; }
    public void setWeight(double weight) { this.weight = weight; }

    public double getVolume() { return volume; }
    public void setVolume(double volume) { this.volume = volume; }

    public CargoType getCargoType() { return cargoType; }
    public void setCargoType(CargoType cargoType) { this.cargoType = cargoType; }

    public Date getCreationDate() { return creationDate; }
    public void setCreationDate(Date creationDate) { this.creationDate = creationDate; }

    public Date getDeliveryDate() { return deliveryDate; }
    public void setDeliveryDate(Date deliveryDate) { this.deliveryDate = deliveryDate; }

    public ContractStatus getStatus() { return status; }
    public void setStatus(ContractStatus status) { this.status = status; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public ClientEntity getClient() { return client; }
    public void setClient(ClientEntity client) { this.client = client; }

    // відображення у текстовому вигляді об'єкта
    public String toString() {
        String clientName = (this.client != null) ? this.client.getName() : "Невідомий клієнт";
        return "Контракт №" + this.id + " (" + clientName + ")";
    }
}
