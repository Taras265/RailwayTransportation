package railwaytransportation.railwaytransportation.UIController;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import railwaytransportation.railwaytransportation.ControllerUtils;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.TransportationPlanStatus;
import railwaytransportation.railwaytransportation.manager.TransportationPlanManager;

import java.util.List;

public class TransportOperatorController {

    @FXML private TableView<TransportationPlanEntity> planTable;
    @FXML private TableColumn<TransportationPlanEntity, String> planFromCol;
    @FXML private TableColumn<TransportationPlanEntity, String> planToCol;
    @FXML private TableColumn<TransportationPlanEntity, String> planTrainCol;
    @FXML private TableColumn<TransportationPlanEntity, TransportationPlanStatus> planStatusCol;
    @FXML private TableColumn<TransportationPlanEntity, Void> planActionCol;

    private final TransportationPlanManager planManager = new TransportationPlanManager();
    private final ObservableList<TransportationPlanEntity> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        try {
            planStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

            planFromCol.setCellValueFactory(d -> new SimpleStringProperty(
                    d.getValue().getDepartureStation() != null ? d.getValue().getDepartureStation().toString() : "-"));
            planToCol.setCellValueFactory(d -> new SimpleStringProperty(
                    d.getValue().getDestinationStation() != null ? d.getValue().getDestinationStation().toString() : "-"));
            planTrainCol.setCellValueFactory(d -> new SimpleStringProperty(
                    d.getValue().getRollingStock() != null ? d.getValue().getRollingStock().toString() : "Не призначено"));

            setupActionButtons();
            refreshTable();
        } catch (Exception e) {
            ControllerUtils.showError("Помилка", "Не вдалося ініціалізувати таблицю: " + e.getMessage());
        }
    }

    private void setupActionButtons() {
        planActionCol.setCellFactory(col -> new TableCell<>() {
            private final Button btnDepart = new Button("Відправити");
            private final Button btnArrive = new Button("Прибув");
            private final Button btnView = new Button("Деталі");
            private final HBox container = new HBox(5, btnView, btnDepart, btnArrive);

            {
                btnView.setOnAction(e -> showPlanDetails(getTableView().getItems().get(getIndex())));

                btnDepart.setOnAction(e -> {
                    if (ControllerUtils.showConfirmation("Підтвердження", "Відправити поїзд у рейс?")) {
                        handleStatusUpdate(getTableView().getItems().get(getIndex()), TransportationPlanStatus.IN_TRANSIT);
                    }
                });

                btnArrive.setOnAction(e -> {
                    if (ControllerUtils.showConfirmation("Підтвердження", "Підтвердити прибуття поїзда?")) {
                        handleStatusUpdate(getTableView().getItems().get(getIndex()), TransportationPlanStatus.COMPLETED);
                    }
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    TransportationPlanEntity plan = getTableView().getItems().get(getIndex());
                    btnDepart.setVisible(plan.getStatus() == TransportationPlanStatus.READY);
                    btnArrive.setVisible(plan.getStatus() == TransportationPlanStatus.IN_TRANSIT);

                    btnDepart.setManaged(plan.getStatus() == TransportationPlanStatus.READY);
                    btnArrive.setManaged(plan.getStatus() == TransportationPlanStatus.IN_TRANSIT);

                    setGraphic(container);
                }
            }
        });
    }

    private void handleStatusUpdate(TransportationPlanEntity plan, TransportationPlanStatus newStatus) {
        try {
            plan.setStatus(newStatus);
            if (newStatus == TransportationPlanStatus.IN_TRANSIT) {
                plan.setDepartureDate(new java.util.Date());
            } else if (newStatus == TransportationPlanStatus.COMPLETED) {
                plan.setArrivalDate(new java.util.Date());
            }
            planManager.updatePlanWithoutEmployee(plan);
            refreshTable();
        } catch (Exception e) {
            ControllerUtils.showError("Помилка", "Не вдалося оновити статус: " + e.getMessage());
        }
    }

    private void refreshTable() {
        EmployeeEntity user = UserSession.getInstance().getUser();
        if (user != null) {
            masterData.setAll(planManager.getOperatorPlans(user.getId()));
            planTable.setItems(masterData);
        }
    }

    private void showPlanDetails(TransportationPlanEntity plan) {
        Stage stage = new Stage();
        stage.setTitle("Деталі плану №" + plan.getId());
        stage.initModality(Modality.APPLICATION_MODAL);

        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        root.getChildren().addAll(
                new Label("ПЛАН ТРАНСПОРТУВАННЯ"),
                new Separator(),
                createDetailLabel("Статус:", plan.getStatus().toString()),
                createDetailLabel("Поїзд:", plan.getRollingStock() != null ? plan.getRollingStock().toString() : "Не призначено"),
                createDetailLabel("Відправлення:",
                        plan.getDepartureStation() != null ? plan.getDepartureStation().toString() : "-"),
                createDetailLabel("Прибуття:",
                        plan.getDestinationStation() != null ? plan.getDestinationStation().toString() : "-"),
                createDetailLabel("Дата виїзду:",
                        plan.getDepartureDate() != null ? plan.getDepartureDate().toString() : "-"),
                createDetailLabel("Дата приїзду:",
                        plan.getArrivalDate() != null ? plan.getArrivalDate().toString() : "-"),
                new Separator(),
                new Label("БРИГАДА ПРАЦІВНИКІВ:")
        );

        List<EmployeeEntity> employees = plan.getEmployees();
        if (employees != null && !employees.isEmpty()) {
            for (EmployeeEntity emp : employees) {
                Label empLabel = new Label("- " + emp);
                empLabel.setPadding(new Insets(0, 0, 0, 10));
                root.getChildren().add(empLabel);
            }
        } else {
            root.getChildren().add(new Label("Працівників ще не призначено"));
        }

        root.getChildren().add(new Separator());

        double height = 400 + (employees != null ? employees.size() * 25 : 0);
        stage.setScene(new Scene(root, 400, height));
        stage.show();
    }

    private HBox createDetailLabel(String key, String value) {
        Label keyLbl = new Label(key);
        Label valLbl = new Label(value != null ? value : "-");
        return new HBox(10, keyLbl, valLbl);
    }

    @FXML
    void handleLogout(ActionEvent event) {
        UserSession.clean();
        ControllerUtils.switchScene(event, "login.fxml");
    }
}