package railwaytransportation.railwaytransportation.entity;

public class ClientEntity {
    private int id; // id
    private String name; // ФІБ клієнта
    private String email; // електрона пошта
    private String phone; // номер телефону

    // конструктор
    public ClientEntity() {}

    // гетери та сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    // відображення у текстовому вигляді об'єкта
    public String toString() { return this.name + ", " + this.email; }
}
