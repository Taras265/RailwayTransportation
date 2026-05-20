package railwaytransportation.railwaytransportation.entity;

import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.RollingStockType;

public class RollingStockEntity {
    private int id; // id
    private RollingStockType type; // тип вантажного складу
    private double weightCapacity; // максимальна перевозима вага
    private double volumeCapacity; // максимальний перевозимий об'єм
    private int manufactureYear; // рік випуску
    private RollingStockStatus status; // статус

    // конструктор
    public RollingStockEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public RollingStockType getType() { return type; }
    public void setType(RollingStockType type) { this.type = type; }

    public double getWeightCapacity() { return weightCapacity; }
    public void setWeightCapacity(double weightCapacity) { this.weightCapacity = weightCapacity; }

    public double getVolumeCapacity() { return volumeCapacity; }
    public void setVolumeCapacity(double volumeCapacity) { this.volumeCapacity = volumeCapacity; }

    public int getManufactureYear() { return manufactureYear; }
    public void setManufactureYear(int manufactureYear) { this.manufactureYear = manufactureYear; }

    public RollingStockStatus getStatus() { return status; }
    public void setStatus(RollingStockStatus status) { this.status = status; }

    // відображення у текстовому вигляді об'єкта
    public String toString() { return "Рухомий склад №" + this.id + ", тип: " + this.type; }
}
