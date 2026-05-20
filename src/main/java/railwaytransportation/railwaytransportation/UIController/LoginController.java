package railwaytransportation.railwaytransportation.UIController;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import railwaytransportation.railwaytransportation.ControllerUtils;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.manager.EmployeeManager;

public class LoginController {

    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;

    private static final EmployeeManager employeeManager = new EmployeeManager();

    @FXML
    void handleLogin(ActionEvent event) { // обробка входу до системи
        try {
            String email = emailField.getText().trim();
            String password = passwordField.getText();

            if (email.isEmpty() || password.isEmpty()) {
                ControllerUtils.showError("Помилка", "Будь ласка, заповніть усі поля!");
                return;
            }

            // спроба входу через менеджер
            EmployeeEntity user = employeeManager.signIn(email, password);

            if (user != null) {
                // якщо успішно - зберігаємо користувача в глобальну сесію
                UserSession.init(user);

                EmployeeRole role = user.getRole();
                if (role == EmployeeRole.ADMIN) {
                    ControllerUtils.switchScene(event, "admin.fxml");
                } else if (role == EmployeeRole.CONTRACT_MANAGER) {
                    ControllerUtils.switchScene(event, "manager.fxml");
                } else if (role == EmployeeRole.LOGISTICIAN) {
                    ControllerUtils.switchScene(event, "logist.fxml");
                } else if (role == EmployeeRole.TRANSPORT_OPERATOR) {
                    ControllerUtils.switchScene(event, "transport_operator.fxml");
                } else if (role == EmployeeRole.ANALYST) {
                    ControllerUtils.switchScene(event, "analyst.fxml");
                }
                ControllerUtils.showSuccess("Успішний вхід",
                        "Вхід успішний! Вітаємо, " + user.getName() + " [" + user.getRole() + "]");
            } else {
                // якщо ні - показуємо помилку
                ControllerUtils.showError("Помилка", "Невірний email або пароль!");
            }
        } catch (RailwayTransportationException e) {
            System.out.println(e.getMessage());
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }
}
