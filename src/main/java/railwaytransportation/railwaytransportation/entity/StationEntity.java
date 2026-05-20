package railwaytransportation.railwaytransportation.entity;

public class StationEntity {
    private int id; // id
    private String name; // назва станції
    private String city; // місто
    private String country; // країна

    // конструктор
    public StationEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    // відображення у текстовому вигляді об'єкта
    public String toString() { return "Станція " + this.name + " міста " + this.city; }
}
