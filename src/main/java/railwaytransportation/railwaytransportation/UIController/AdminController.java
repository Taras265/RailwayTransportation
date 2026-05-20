package railwaytransportation.railwaytransportation.UIController;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import railwaytransportation.railwaytransportation.ControllerUtils;
import railwaytransportation.railwaytransportation.RailwayTransportationException;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.EmployeeEntity;
import railwaytransportation.railwaytransportation.entity.RollingStockEntity;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.enums.EmployeeRole;
import railwaytransportation.railwaytransportation.enums.RollingStockStatus;
import railwaytransportation.railwaytransportation.enums.RollingStockType;
import railwaytransportation.railwaytransportation.manager.EmployeeManager;
import railwaytransportation.railwaytransportation.manager.RollingStockManager;
import railwaytransportation.railwaytransportation.manager.StationManager;

public class AdminController {

    @FXML
    private TableColumn<EmployeeEntity, Void> empActionCol;
    @FXML
    private TableColumn<EmployeeEntity, String> empEmailCol;
    @FXML
    private TableColumn<EmployeeEntity, String> empNameCol;
    @FXML
    private TableColumn<EmployeeEntity, String> empPhoneCol;
    @FXML
    private TableColumn<EmployeeEntity, String> empRoleCol;
    @FXML
    private TableView<EmployeeEntity> employeeTable;

    @FXML
    private ComboBox<EmployeeRole> filterRoleCombo;
    @FXML
    private ComboBox<RollingStockStatus> filterTrainStatus;
    @FXML
    private ComboBox<RollingStockType> filterTrainType;

    @FXML
    private TextField newEmpEmail;
    @FXML
    private TextField newEmpName;
    @FXML
    private PasswordField newEmpPass;
    @FXML
    private TextField newEmpPhone;
    @FXML
    private ComboBox<EmployeeRole> newEmpRole;

    @FXML
    private TextField newStCity;
    @FXML
    private TextField newStCountry;
    @FXML
    private TextField newStName;

    @FXML
    private ComboBox<RollingStockStatus> newTrainStatus;
    @FXML
    private ComboBox<RollingStockType> newTrainType;
    @FXML
    private TextField newTrainVolume;
    @FXML
    private TextField newTrainWeight;
    @FXML
    private TextField newTrainYear;

    @FXML
    private TextField searchStationField;
    @FXML
    private TableColumn<StationEntity, Void> stActionCol;
    @FXML
    private TableColumn<StationEntity, String> stCityCol;
    @FXML
    private TableColumn<StationEntity, String> stCountryCol;
    @FXML
    private TableColumn<StationEntity, String> stNameCol;
    @FXML
    private TableView<StationEntity> stationTable;

    @FXML
    private TableColumn<RollingStockEntity, Void> trainActionCol;
    @FXML
    private TableColumn<RollingStockEntity, Integer> trainIdCol;
    @FXML
    private TableColumn<RollingStockEntity, RollingStockStatus> trainStatusCol;
    @FXML
    private TableView<RollingStockEntity> trainTable;
    @FXML
    private TableColumn<RollingStockEntity, RollingStockType> trainTypeCol;
    @FXML
    private TableColumn<RollingStockEntity, Double> trainWeightCol;

    @FXML
    private TitledPane stationFormPane;
    @FXML
    private TitledPane trainFormPane;
    @FXML
    private TitledPane employeeFormPane;

    @FXML
    private Label passLabel;

    private final StationManager stationManager = new StationManager();
    private final ObservableList<StationEntity> stationList = FXCollections.observableArrayList();
    private final RollingStockManager stockManager = new RollingStockManager();
    private final ObservableList<RollingStockEntity> stockList = FXCollections.observableArrayList();
    private final EmployeeManager employeeManager = new EmployeeManager();
    private final ObservableList<EmployeeEntity> employeeList = FXCollections.observableArrayList();

    private StationEntity stationToEdit = null;
    private RollingStockEntity stockToEdit = null;
    private EmployeeEntity employeeToEdit = null;

    @FXML
    public void initialize() {
        try {
            stNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            stCityCol.setCellValueFactory(new PropertyValueFactory<>("city"));
            stCountryCol.setCellValueFactory(new PropertyValueFactory<>("country"));

            trainIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            trainTypeCol.setCellValueFactory(new PropertyValueFactory<>("type"));
            trainWeightCol.setCellValueFactory(new PropertyValueFactory<>("weightCapacity"));
            trainStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

            empNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            empEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
            empPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));
            empRoleCol.setCellValueFactory(new PropertyValueFactory<>("role"));

            newTrainType.setItems(FXCollections.observableArrayList(RollingStockType.values()));
            newTrainStatus.setItems(FXCollections.observableArrayList(RollingStockStatus.values()));

            ObservableList<EmployeeRole> nonAdminRoles = FXCollections.observableArrayList(EmployeeRole.values());
            nonAdminRoles.remove(EmployeeRole.ADMIN);
            newEmpRole.setItems(nonAdminRoles);
            filterRoleCombo.setItems(nonAdminRoles);

            filterTrainType.setItems(FXCollections.observableArrayList(RollingStockType.values()));
            filterTrainStatus.setItems(FXCollections.observableArrayList(RollingStockStatus.values()));

            addButtonToTableStation();
            addTrainButtonsToTable();
            addEmployeeButtonsToTable();

            refreshAllTables();
            setupFilterClearing();
        } catch (RailwayTransportationException e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    private void refreshAllTables() {
        refreshStationTable();
        refreshStockTable();
        refreshEmployeeTable();
    }

    private void refreshEmployeeTable() {
        employeeList.setAll(employeeManager.getAllEmployees());
        employeeTable.setItems(employeeList);
    }

    private void refreshStationTable() {
        stationList.setAll(stationManager.getAllStations());
        stationTable.setItems(stationList);
    }

    private void refreshStockTable() {
        stockList.setAll(stockManager.getAllStocks());
        trainTable.setItems(stockList);
    }

    private void addEmployeeButtonsToTable() {
        empActionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Редагувати");
            private final Button deleteBtn = new Button("Видалити");
            private final HBox container = new HBox(10, editBtn, deleteBtn);
            {
                deleteBtn.getStyleClass().add("button-delete");
                deleteBtn.setOnAction(event -> {
                    EmployeeEntity data = getTableView().getItems().get(getIndex());
                    employeeManager.deleteEmployee(data.getId());
                    refreshEmployeeTable();
                });

                editBtn.setOnAction(event -> {
                    employeeToEdit = getTableView().getItems().get(getIndex());
                    newEmpName.setText(employeeToEdit.getName());
                    newEmpEmail.setText(employeeToEdit.getEmail());
                    newEmpPhone.setText(employeeToEdit.getPhone());
                    newEmpRole.setValue(employeeToEdit.getRole());

                    newEmpPass.setPromptText("Залиште порожнім, щоб не змінювати");
                    employeeFormPane.setExpanded(true);
                    employeeFormPane.setText("Редагування робітника ID: " + employeeToEdit.getId());
                    passLabel.setVisible(false);
                    newEmpPass.setVisible(false);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void addButtonToTableStation() {
        stActionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Редагувати");
            private final Button deleteBtn = new Button("Видалити");
            private final HBox container = new HBox(10, editBtn, deleteBtn);
            {
                deleteBtn.getStyleClass().add("button-delete");
                deleteBtn.setOnAction(event -> {
                    StationEntity data = getTableView().getItems().get(getIndex());
                    stationManager.deleteStation(data.getId());
                    refreshStationTable();
                });

                editBtn.setOnAction(event -> {
                    stationToEdit = getTableView().getItems().get(getIndex());
                    newStName.setText(stationToEdit.getName());
                    newStCity.setText(stationToEdit.getCity());
                    newStCountry.setText(stationToEdit.getCountry());

                    stationFormPane.setExpanded(true);
                    stationFormPane.setText("Редагування станції ID: " + stationToEdit.getId());
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    private void addTrainButtonsToTable() {
        trainActionCol.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Редагувати");
            private final Button deleteBtn = new Button("Видалити");
            private final HBox container = new HBox(10, editBtn, deleteBtn);
            {
                deleteBtn.setOnAction(event -> {
                    RollingStockEntity data = getTableView().getItems().get(getIndex());
                    stockManager.deleteStock(data.getId());
                    refreshStockTable();
                });

                editBtn.setOnAction(event -> {
                    stockToEdit = getTableView().getItems().get(getIndex());
                    newTrainType.setValue(stockToEdit.getType());
                    newTrainStatus.setValue(stockToEdit.getStatus());
                    newTrainWeight.setText(String.valueOf(stockToEdit.getWeightCapacity()));
                    newTrainVolume.setText(String.valueOf(stockToEdit.getVolumeCapacity()));
                    newTrainYear.setText(String.valueOf(stockToEdit.getManufactureYear()));

                    trainFormPane.setText("Редагування складу ID: " + stockToEdit.getId());
                    trainFormPane.setExpanded(true);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : container);
            }
        });
    }

    @FXML
    void addEmployee(ActionEvent event) {
        try {
            String name = newEmpName.getText().trim();
            String email = newEmpEmail.getText().trim();
            String password = newEmpPass.getText();
            EmployeeRole role = newEmpRole.getValue();

            if (name.isEmpty() || email.isEmpty() || role == null) {
                ControllerUtils.showError("Помилка", "Заповніть обов'язкові поля!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження", "Зберегти зміни для робітника?")) return;

            EmployeeEntity emp = (employeeToEdit != null) ? employeeToEdit : new EmployeeEntity();
            emp.setName(name);
            emp.setEmail(email);
            emp.setPhone(newEmpPhone.getText().trim());
            emp.setRole(role);

            if (employeeToEdit == null) {
                if (password.isEmpty()) {
                    ControllerUtils.showError("Помилка", "Пароль обов'язковий!");
                    return;
                }
                emp.setPassword(password);
                employeeManager.addEmployee(emp);
            } else {
                employeeManager.updateEmployee(emp);
            }

            resetEmployeeForm();
            refreshEmployeeTable();
        } catch (RailwayTransportationException e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    @FXML
    void addStation(ActionEvent event) {
        try {
            String name = newStName.getText().trim();
            String city = newStCity.getText().trim();
            String country = newStCountry.getText().trim();
            if (name.isEmpty() || city.isEmpty() || country.isEmpty()) {
                ControllerUtils.showError("Помилка", "Назва станції порожня!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження", "Зберегти станцію?")) return;

            StationEntity st = (stationToEdit != null) ? stationToEdit : new StationEntity();
            st.setName(name);
            st.setCity(city);
            st.setCountry(country);

            if (stationToEdit == null) stationManager.addStation(st);
            else stationManager.updateStation(st);

            resetStationForm();
            refreshStationTable();
        } catch (RailwayTransportationException e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    @FXML
    void addTrain(ActionEvent event) {
        try {
            RollingStockType type = newTrainType.getValue();
            RollingStockStatus status = newTrainStatus.getValue();
            String weightText = newTrainWeight.getText().trim();
            String volumeText = newTrainVolume.getText().trim();
            String yearText = newTrainYear.getText().trim();

            if (type == null || status == null || weightText.isEmpty()
                    || volumeText.isEmpty() || yearText.isEmpty()) {
                ControllerUtils.showError("Помилка валідації",
                        "Будь ласка, заповніть усі поля перед збереженням!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження",
                    "Ви впевнені, що хочете зберегти цей рухомий склад?")) {
                return;
            }

            RollingStockEntity stock = (stockToEdit != null) ? stockToEdit : new RollingStockEntity();
            stock.setType(type);
            stock.setStatus(status);
            stock.setWeightCapacity(Double.parseDouble(weightText));
            stock.setVolumeCapacity(Double.parseDouble(volumeText));
            stock.setManufactureYear(Integer.parseInt(yearText));

            if (stockToEdit == null) stockManager.addStock(stock);
            else stockManager.updateStock(stock);

            resetTrainForm();
            refreshStockTable();
        } catch (NumberFormatException e) {
            ControllerUtils.showError("Помилка", "Некоректні числові дані!");
        } catch (RailwayTransportationException e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    @FXML
    void filterEmployees(ActionEvent event) {
        EmployeeRole role = filterRoleCombo.getValue();
        if (role == null) refreshEmployeeTable();
        else employeeTable.setItems(FXCollections.observableArrayList(employeeManager.getFilteredEmployees(role)));
    }

    @FXML
    void filterStations(ActionEvent event) {
        String query = searchStationField.getText().trim();
        if (query.isEmpty()) refreshStationTable();
        else stationTable.setItems(FXCollections.observableArrayList(stationManager.searchStations(query)));
    }

    @FXML
    void filterTrains(ActionEvent event) {
        RollingStockEntity filter = new RollingStockEntity();
        filter.setType(filterTrainType.getValue());
        filter.setStatus(filterTrainStatus.getValue());
        trainTable.setItems(FXCollections.observableArrayList(stockManager.getFilteredStocks(filter)));
    }

    private void resetEmployeeForm() {
        newEmpName.clear(); newEmpEmail.clear(); newEmpPhone.clear(); newEmpPass.clear();
        newEmpRole.setValue(null);
        employeeFormPane.setExpanded(false);
        passLabel.setVisible(true); newEmpPass.setVisible(true);
        employeeToEdit = null;
    }

    private void resetStationForm() {
        newStName.clear(); newStCity.clear(); newStCountry.clear();
        stationFormPane.setExpanded(false);
        stationFormPane.setText("Додати нову станцію");
        stationToEdit = null;
    }

    private void resetTrainForm() {
        newTrainType.setValue(null); newTrainStatus.setValue(null);
        newTrainWeight.clear(); newTrainVolume.clear(); newTrainYear.clear();
        trainFormPane.setExpanded(false);
        trainFormPane.setText("Додати новий рухомий склад");
        stockToEdit = null;
    }

    private void setupFilterClearing() {
        filterRoleCombo.setOnMouseClicked(e -> { if (e.getButton() == MouseButton.SECONDARY) filterRoleCombo.setValue(null); });
        filterTrainType.setOnMouseClicked(e -> { if (e.getButton() == MouseButton.SECONDARY) filterTrainType.setValue(null); });
        filterTrainStatus.setOnMouseClicked(e -> { if (e.getButton() == MouseButton.SECONDARY) filterTrainStatus.setValue(null); });
    }

    @FXML
    void handleLogout(ActionEvent event) {
        UserSession.clean();
        ControllerUtils.switchScene(event, "login.fxml");
    }
}