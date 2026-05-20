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
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.*;
import railwaytransportation.railwaytransportation.enums.*;
import railwaytransportation.railwaytransportation.manager.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

public class LogistController {

    @FXML private TitledPane PlanFormPane, wasteFormPane;
    @FXML private TableView<TransportationPlanEntity> PlanTable;
    @FXML private TableView<ContractEntity> contractTable;
    @FXML private TableView<WasteEntity> wasteTable;

    @FXML private TableColumn<TransportationPlanEntity, Integer> planIdCol;
    @FXML private TableColumn<TransportationPlanEntity, TransportationPlanStatus> planStatusCol;
    @FXML private TableColumn<TransportationPlanEntity, String> planFromCol, planToCol, rollingStockCol;
    @FXML private TableColumn<TransportationPlanEntity, Void> planActionCol;

    @FXML private TableColumn<ContractEntity, Integer> contIdCol;
    @FXML private TableColumn<ContractEntity, CargoType> contCargoCol;
    @FXML private TableColumn<ContractEntity, Date> contDateCol;
    @FXML private TableColumn<ContractEntity, Double> contPriceCol;
    @FXML private TableColumn<ContractEntity, ContractStatus> contStatusCol;
    @FXML private TableColumn<ContractEntity, Void> contActionCol;

    @FXML private TableColumn<WasteEntity, WasteType> wasteTypeCol;
    @FXML private TableColumn<WasteEntity, Double> wasteValueCol;
    @FXML private TableColumn<WasteEntity, Void> wasteActionCol;

    @FXML private DatePicker filterStartDate;
    @FXML private DatePicker filterEndDate;

    @FXML private TextField filterContractIdField, filterPlanIdField, newWasteAmount;
    @FXML private ComboBox<TransportationPlanEntity> newWastePlanPlan;
    @FXML private ComboBox<WasteType> newWasteType;
    @FXML private ComboBox<RollingStockEntity> newRollingStock;
    @FXML private ComboBox<ContractEntity> newPlanContract;
    @FXML private ListView<EmployeeEntity> newPlanEmployees;
    @FXML private ComboBox<StationEntity> newPlanFrom, newPlanTo;
    @FXML private ComboBox<TransportationPlanStatus> newPlanStatus;

    private final ContractManager contractManager = new ContractManager();
    private final TransportationPlanManager planManager = new TransportationPlanManager();
    private final RollingStockManager rollingStockManager = new RollingStockManager();
    private final StationManager stationManager = new StationManager();
    private final EmployeeManager employeeManager = new EmployeeManager();
    private final WasteManager wasteManager = new WasteManager();

    private final ObservableList<ContractEntity> activeContracts = FXCollections.observableArrayList();
    private final ObservableList<TransportationPlanEntity> plansList = FXCollections.observableArrayList();
    private final ObservableList<WasteEntity> wastesList = FXCollections.observableArrayList();

    private WasteEntity wasteToEdit = null;
    private TransportationPlanEntity planToEdit = null;

    @FXML
    public void initialize() {
        try {
            contIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            contCargoCol.setCellValueFactory(new PropertyValueFactory<>("cargoType"));
            contDateCol.setCellValueFactory(new PropertyValueFactory<>("creationDate"));
            contPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
            contStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

            contActionCol.setCellFactory(column -> new TableCell<>() {
                private final Button btn = new Button("Переглянути");
                { btn.setOnAction(e -> showContractDetails(getTableView().getItems().get(getIndex()))); }
                @Override protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : btn);
                }
            });

            planIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            planStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));
            planFromCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDepartureStation() != null ? d.getValue().getDepartureStation().getName() : "-"));
            planToCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDestinationStation() != null ? d.getValue().getDestinationStation().getName() : "-"));
            rollingStockCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRollingStock() != null ? d.getValue().getRollingStock().toString() : "-"));

            planActionCol.setCellFactory(column -> new TableCell<>() {
                private final Button editBtn = new Button("Редагувати");
                private final Button viewBtn = new Button("Переглянути");
                private final HBox container = new HBox(5, editBtn, viewBtn);
                {
                    editBtn.setOnAction(e -> prepareEditPlan(getTableView().getItems().get(getIndex())));
                    viewBtn.setOnAction(e -> showPlanDetails(getTableView().getItems().get(getIndex())));
                }
                @Override protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : container);
                }
            });

            wasteTypeCol.setCellValueFactory(new PropertyValueFactory<>("wasteType"));
            wasteValueCol.setCellValueFactory(new PropertyValueFactory<>("amount"));

            wasteActionCol.setCellFactory(column -> new TableCell<>() {
                private final Button editBtn = new Button("Редагувати");
                private final Button viewBtn = new Button("Переглянути");
                private final HBox container = new HBox(5, editBtn, viewBtn);
                {
                    editBtn.setOnAction(e -> prepareEditWaste(getTableView().getItems().get(getIndex())));
                    viewBtn.setOnAction(e -> showWasteDetails(getTableView().getItems().get(getIndex())));
                }
                @Override protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : container);
                }
            });

            setupComboBoxes();
            refreshContracts();
        } catch (Exception e) {
            ControllerUtils.showError("Помилка", "Не вдалося завантажити дані: " + e.getMessage());
        }
    }

    private void setupComboBoxes() {
        newPlanStatus.setItems(FXCollections.observableArrayList(TransportationPlanStatus.values()));
        newRollingStock.setItems(FXCollections.observableArrayList(rollingStockManager.getAllStocks()));

        ObservableList<EmployeeEntity> operators = FXCollections.observableArrayList(employeeManager.getFilteredEmployees(EmployeeRole.TRANSPORT_OPERATOR));
        newPlanEmployees.setItems(operators);
        newPlanEmployees.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);

        ObservableList<StationEntity> stations = FXCollections.observableArrayList(stationManager.getAllStations());
        newPlanFrom.setItems(stations);
        newPlanTo.setItems(stations);

        newPlanContract.setItems(activeContracts);
        newWasteType.setItems(FXCollections.observableArrayList(WasteType.values()));
        newWastePlanPlan.setItems(plansList);
    }

    private void refreshContracts() {
        activeContracts.setAll(contractManager.getActiveContracts());
        contractTable.setItems(activeContracts);
    }

    @FXML
    void addPlan(ActionEvent event) {
        try {
            ContractEntity selectedContract = newPlanContract.getValue();
            TransportationPlanStatus status = newPlanStatus.getValue();
            RollingStockEntity stock = newRollingStock.getValue();
            StationEntity from = newPlanFrom.getValue();
            StationEntity to = newPlanTo.getValue();

            if (selectedContract == null || status == null
                    || stock == null || from == null || to == null) {
                ControllerUtils.showError("Помилка", "Заповніть обов'язкові поля!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження",
                    "Зберегти цей план?")) return;

            TransportationPlanEntity plan = (planToEdit != null) ?
                    planToEdit : new TransportationPlanEntity();

            plan.setContract(selectedContract);
            plan.setStatus(status);
            plan.setRollingStock(stock);
            plan.setDepartureStation(from);
            plan.setDestinationStation(to);

            List<Integer> empIds = newPlanEmployees.getSelectionModel().getSelectedItems()
                    .stream().map(EmployeeEntity::getId).collect(Collectors.toList());

            if (planToEdit != null) {
                planManager.updatePlan(plan, empIds);
            } else {
                planManager.addPlan(plan);
            }

            resetPlanForm();
            filterPlans(null);
        } catch (Exception e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    @FXML
    void addWaste(ActionEvent event) {
        try {
            String amountText = newWasteAmount.getText().trim();
            WasteType type = newWasteType.getValue();
            TransportationPlanEntity plan = newWastePlanPlan.getValue();

            if (amountText.isEmpty() || type == null || plan == null) {
                ControllerUtils.showError("Помилка",
                        "Заповніть обов'язкові поля!");
                return;
            }

            double amount = Double.parseDouble(amountText);
            if (amount <= 0) {
                ControllerUtils.showError("Помилка", "Сума витрати повинна бути більшою за нуль.");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження", "Зберегти цю витрату?")) return;

            WasteEntity waste = (wasteToEdit != null) ? wasteToEdit : new WasteEntity();
            waste.setWasteType(type);
            waste.setAmount(amount);
            waste.setTransportationPlan(plan);

            if (wasteToEdit != null) {
                wasteManager.updateWaste(waste);
            } else {
                wasteManager.addWaste(waste);
            }

            resetWasteForm();
            filterWastes(null);
        } catch (NumberFormatException e) {
            ControllerUtils.showError("Помилка",
                    "Некоректний формат суми.");
        } catch (RailwayTransportationException e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    private void prepareEditPlan(TransportationPlanEntity plan) {
        planToEdit = plan;
        newPlanStatus.setValue(plan.getStatus());
        newRollingStock.setValue(plan.getRollingStock());
        newPlanFrom.setValue(plan.getDepartureStation());
        newPlanTo.setValue(plan.getDestinationStation());
        newPlanContract.setValue(plan.getContract());

        PlanFormPane.setExpanded(true);
        PlanFormPane.setText("Редагування плану №" + plan.getId());
    }

    private void prepareEditWaste(WasteEntity waste) {
        wasteToEdit = waste;
        newWasteType.setValue(waste.getWasteType());
        newWasteAmount.setText(String.valueOf(waste.getAmount()));
        newWastePlanPlan.setValue(waste.getTransportationPlan());

        wasteFormPane.setExpanded(true);
        wasteFormPane.setText("Редагування витрати №" + waste.getId());
    }

    private void resetPlanForm() {
        planToEdit = null;
        newPlanStatus.setValue(null);
        newRollingStock.setValue(null);
        newPlanContract.setValue(null);
        newPlanFrom.setValue(null);
        newPlanTo.setValue(null);
        newPlanEmployees.getSelectionModel().clearSelection();
        PlanFormPane.setExpanded(false);
        PlanFormPane.setText("Додати новий план");
    }

    private void resetWasteForm() {
        wasteToEdit = null;
        newWasteAmount.clear();
        newWasteType.setValue(null);
        newWastePlanPlan.setValue(null);
        wasteFormPane.setExpanded(false);
        wasteFormPane.setText("Додати витрату");
    }

    @FXML
    void filterPlans(ActionEvent event) {
        String filterId = filterContractIdField.getText().trim();
        if (filterId.isEmpty()) {
            plansList.clear();
            return;
        }
        try {
            TransportationPlanEntity filter = new TransportationPlanEntity();
            ContractEntity c = new ContractEntity();
            c.setId(Integer.parseInt(filterId));
            filter.setContract(c);

            if (filterStartDate.getValue() != null && filterEndDate.getValue() != null) {
                Date start = java.sql.Date.valueOf(filterStartDate.getValue());
                Date end = java.sql.Date.valueOf(filterEndDate.getValue());

                filter.setDepartureDate(start);
                filter.setArrivalDate(end);
            }

            plansList.setAll(planManager.getFilteredPlans(filter));
            PlanTable.setItems(plansList);
        } catch (NumberFormatException e) {
            ControllerUtils.showError("Помилка", "ID має бути числом");
        }
    }

    @FXML
    void filterWastes(ActionEvent event) {
        String filterId = filterPlanIdField.getText().trim();
        if (filterId.isEmpty()) {
            wastesList.clear();
            return;
        }
        try {
            WasteEntity filter = new WasteEntity();
            TransportationPlanEntity p = new TransportationPlanEntity();
            p.setId(Integer.parseInt(filterId));
            filter.setTransportationPlan(p);

            wastesList.setAll(wasteManager.getFilteredWastes(filter));
            wasteTable.setItems(wastesList);
        } catch (NumberFormatException e) {
            ControllerUtils.showError("Помилка", "ID має бути числом");
        }
    }

    private void showContractDetails(ContractEntity contract) {
        Stage stage = new Stage();
        stage.setTitle("Деталі контракту №" + contract.getId());
        stage.initModality(Modality.APPLICATION_MODAL);
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                new Label("ІНФОРМАЦІЯ ПРО КОНТРАКТ"),
                new Separator(),
                createDetailLabel("Клієнт:", contract.getClient().getName()),
                createDetailLabel("Тип вантажу:", contract.getCargoType().toString()),
                createDetailLabel("Ціна:", contract.getPrice() + " грн"),
                createDetailLabel("Дата доставки:", contract.getDeliveryDate().toString())
        );
        stage.setScene(new Scene(root, 350, 400));
        stage.show();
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
                createDetailLabel("Відправлення:", plan.getDepartureStation().toString()),
                createDetailLabel("Прибуття:", plan.getDestinationStation().toString()),
                createDetailLabel("Дата виїзду:", plan.getDepartureDate() != null ? plan.getDepartureDate().toString() : "-"),
                createDetailLabel("Дата приїзду:", plan.getArrivalDate() != null ? plan.getArrivalDate().toString() : "-"),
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
            Label noEmpLabel = new Label("Працівників ще не призначено");
            root.getChildren().add(noEmpLabel);
        }

        root.getChildren().add(new Separator());

        double height = 400 + (employees != null ? employees.size() * 25 : 0);
        stage.setScene(new Scene(root, 400, height));
        stage.show();
    }

    private void showWasteDetails(WasteEntity waste) {
        Stage stage = new Stage();
        stage.setTitle("Деталі витрати");
        stage.initModality(Modality.APPLICATION_MODAL);
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                new Label("ДЕТАЛІ ВИТРАТИ"),
                new Separator(),
                createDetailLabel("Тип:", waste.getWasteType().toString()),
                createDetailLabel("Сума:", waste.getAmount() + " грн"),
                createDetailLabel("План №:", String.valueOf(waste.getTransportationPlan().getId()))
        );
        stage.setScene(new Scene(root, 300, 250));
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