package railwaytransportation.railwaytransportation.entity;

import railwaytransportation.railwaytransportation.enums.WasteType;

public class WasteEntity {
    private int id; // id
    private WasteType wasteType; // тип витрат
    private double amount; // кількість витрат (у грн)
    private TransportationPlanEntity transportationPlan; // зв'язок з планом транспортування

    // конструктор
    public WasteEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public WasteType getWasteType() { return wasteType; }
    public void setWasteType(WasteType wasteType) { this.wasteType = wasteType; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public TransportationPlanEntity getTransportationPlan() { return transportationPlan; }
    public void setTransportationPlan(TransportationPlanEntity transportationPlan) { this.transportationPlan = transportationPlan; }

    // відображення у текстовому вигляді об'єкта
    public String toString() { return "Трата плану №" + this.transportationPlan.getId(); }
}
