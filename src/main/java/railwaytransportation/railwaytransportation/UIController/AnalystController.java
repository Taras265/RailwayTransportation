package railwaytransportation.railwaytransportation.UIController;

import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import railwaytransportation.railwaytransportation.ControllerUtils;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.manager.AnalystManager;
import railwaytransportation.railwaytransportation.manager.EmployeeManager;
import railwaytransportation.railwaytransportation.manager.RollingStockManager;
import railwaytransportation.railwaytransportation.manager.StationManager;

import java.util.Map;

public class AnalystController {
    @FXML private Label activeTrainsLabel, idleTrainsLabel, repairTrainsLabel, totalTrainsLabel;
    @FXML private Label avgProfitLabel, avgWasteLabel, popularFromLabel, popularToLabel;

    @FXML private TableView<Map.Entry<String, Integer>> employeesTable;
    @FXML private TableColumn<Map.Entry<String, Integer>, String> empNameCol;
    @FXML private TableColumn<Map.Entry<String, Integer>, Integer> empTripsCol;

    @FXML private TableView<Map<String, Object>> contractsTable;
    @FXML private TableColumn<Map<String, Object>, Integer> contractIdCol;
    @FXML private TableColumn<Map<String, Object>, Double> contractIncomeCol;
    @FXML private TableColumn<Map<String, Object>, Double> contractWasteCol;
    @FXML private TableColumn<Map<String, Object>, Double> contractProfitCol;

    @FXML private Label priorityRepairLabel;

    private final AnalystManager analystManager = new AnalystManager();
    private final RollingStockManager rollingStockManager = new RollingStockManager();
    private final EmployeeManager employeeManager = new EmployeeManager();
    private final StationManager stationManager = new StationManager();

    @FXML
    public void initialize() {
        setupTables();
        refreshData();
    }

    private void setupTables() {
        empNameCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getKey()));
        empTripsCol.setCellValueFactory(data -> new SimpleObjectProperty<>(data.getValue().getValue()));

        contractIdCol.setCellValueFactory(data -> new SimpleObjectProperty<>((Integer) data.getValue().get("id")));
        contractIncomeCol.setCellValueFactory(data -> new SimpleObjectProperty<>((Double) data.getValue().get("income")));
        contractWasteCol.setCellValueFactory(data -> new SimpleObjectProperty<>((Double) data.getValue().get("waste")));
        contractProfitCol.setCellValueFactory(data -> new SimpleObjectProperty<>((Double) data.getValue().get("profit")));
    }

    private void refreshData() {
        employeesTable.setItems(FXCollections.observableArrayList(analystManager.getTopEmployees().entrySet()));

        var contractStats = analystManager.getContractStats();
        contractsTable.setItems(FXCollections.observableArrayList(contractStats));

        Map<String, Double> globalStats = analystManager.getGlobalFinancials();

        avgWasteLabel.setText(String.format("Загальні витрати: %.2f грн", globalStats.get("totalWaste")));
        avgProfitLabel.setText(String.format("Загальний прибуток: %.2f грн", globalStats.get("totalProfit")));

        var stations = analystManager.getStationStats();
        popularFromLabel.setText("Популярна станція звідки: " + stations.getOrDefault("popularFrom", "-"));
        popularToLabel.setText("Популярна станція куди: " + stations.getOrDefault("popularTo", "-"));

        var trainStats = analystManager.getTrainStats();
        int active = trainStats.getOrDefault("IN_USE", 0);
        int idle = trainStats.getOrDefault("AVAILABLE", 0);
        int repair = trainStats.getOrDefault("REPAIR", 0);
        int decommissioned = trainStats.getOrDefault("DECOMMISSIONED", 0);
        activeTrainsLabel.setText(String.valueOf(active));
        repairTrainsLabel.setText(String.valueOf(repair));
        idleTrainsLabel.setText(String.valueOf(idle));
        totalTrainsLabel.setText(String.valueOf(active + repair + idle + decommissioned));


        updateRepairPriority();
    }

    private void updateRepairPriority() {
        try {
            var priorityTrains = rollingStockManager.getMostPowerfulTrainsInRepair();

            if (priorityTrains != null && !priorityTrains.isEmpty()) {
                var topTrain = priorityTrains.get(0);

                priorityRepairLabel.setText(String.format(
                        "УВАГА! Потяг №%d (%s) потужністю %.0f т потребує пріоритетного ремонту!",
                        topTrain.getId(),
                        topTrain.getType().toString(),
                        topTrain.getWeightCapacity()
                ));
                priorityRepairLabel.setStyle("-fx-text-fill: #c62828; -fx-font-weight: bold;");
            } else {
                priorityRepairLabel.setText("Критичних простоїв надпотужної техніки не виявлено.");
                priorityRepairLabel.setStyle("-fx-text-fill: #2e7d32;");
            }
        } catch (Exception e) {
            priorityRepairLabel.setText("Помилка аналізу пріоритетів.");
        }
    }

    @FXML
    void handleLogout(ActionEvent event) {
        UserSession.clean();
        ControllerUtils.switchScene(event, "login.fxml");
    }

    @FXML
    void showIdleEmployeesList(ActionEvent event) {
        var list = employeeManager.getIdleEmployees().stream()
                .map(e -> e.getName() + " (ID: " + e.getId() + ")")
                .toList();
        showListWindow("Оператори в резерві", list);
    }

    @FXML
    void showNoDeparturesList(ActionEvent event) {
        var list = stationManager.getStationsWithNoDepartures().stream()
                .map(s -> s.getName())
                .toList();
        showListWindow("Станції без відправлень", list);
    }

    @FXML
    void showNoArrivalsList(ActionEvent event) {
        var list = stationManager.getStationsWithNoArrivals().stream()
                .map(s -> s.getName())
                .toList();
        showListWindow("Станції без прибуттів", list);
    }

    @FXML
    void handleRiskReport(ActionEvent event) {
        try {
            var riskData = analystManager.getGeneralRiskReport();

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Загальний звіт по ризиках");

            TableView<Map<String, String>> table = new TableView<>();
            table.setItems(FXCollections.observableArrayList(riskData));

            TableColumn<Map<String, String>, String> objectCol = new TableColumn<>("Об'єкт / Ресурс");
            objectCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("object")));
            objectCol.setPrefWidth(250);

            TableColumn<Map<String, String>, String> riskCol = new TableColumn<>("Тип ризику");
            riskCol.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().get("risk")));
            riskCol.setPrefWidth(220);

            table.getColumns().addAll(objectCol, riskCol);

            VBox layout = new VBox(10);
            layout.setPadding(new Insets(15));
            Label headerLabel = new Label("Аналіз критичних показників системи");

            layout.getChildren().addAll(headerLabel, table);
            VBox.setVgrow(table, javafx.scene.layout.Priority.ALWAYS);

            Scene scene = new Scene(layout, 500, 400);
            stage.setScene(scene);
            stage.show();

        } catch (Exception e) {
            ControllerUtils.showError("Помилка", "Не вдалося згенерувати звіт");
        }
    }

    private void showListWindow(String title, java.util.List<?> items) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.setTitle(title);

        ListView<String> listView = new ListView<>();
        if (!items.isEmpty()) {
            items.forEach(item -> listView.getItems().add(item.toString()));
        }

        VBox layout = new VBox(10, new Label(title), listView);
        layout.setPadding(new Insets(10));
        Scene scene = new Scene(layout, 400, 300);
        stage.setScene(scene);
        stage.show();
    }
}