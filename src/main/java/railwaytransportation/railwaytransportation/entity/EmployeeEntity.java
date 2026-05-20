package railwaytransportation.railwaytransportation.entity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;

import java.util.List;

public class EmployeeEntity {
    private int id; // id
    private String name; // ФІБ робітника
    private String email; // електрона пошта
    private String phone; // номер телефону
    private EmployeeRole role; // роль користувача у системі
    private String password; // пароль
    // зв'язок багато до багатьох з планами транспортування
    private List<TransportationPlanEntity> plans;

    public EmployeeEntity() {} // конструктор

    // гетери ти сетери
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public EmployeeRole getRole() { return role; }
    public void setRole(EmployeeRole role) { this.role = role; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public List<TransportationPlanEntity> getPlans() { return plans; }
    public void setPlans(List<TransportationPlanEntity> plans) { this.plans = plans; }

    // відображення у текстовому вигляді об'єкта
    public String toString() { return this.name + ", " + this.email; }
}
