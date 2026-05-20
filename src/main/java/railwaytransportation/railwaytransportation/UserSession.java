package railwaytransportation.railwaytransportation;

import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;

public class UserSession {
    private static UserSession instance;
    private final EmployeeEntity currentUser;

    private UserSession(EmployeeEntity user) {
        this.currentUser = user;
    }

    // Викликається при успішному signIn
    public static void init(EmployeeEntity user) {
        instance = new UserSession(user);
    }

    public static UserSession getInstance() { return instance; }

    public EmployeeEntity getUser() { return currentUser; }

    public boolean checkRole(EmployeeRole role) {
        return currentUser.getRole() == role;
    }

    public static void clean() { instance = null; }
}
