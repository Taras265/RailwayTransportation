package railwaytransportation.railwaytransportation.UIController;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import railwaytransportation.railwaytransportation.ControllerUtils;
import railwaytransportation.railwaytransportation.UserSession;
import railwaytransportation.railwaytransportation.entity.ClientEntity;
import railwaytransportation.railwaytransportation.entity.ContractEntity;
import railwaytransportation.railwaytransportation.entity.StationEntity;
import railwaytransportation.railwaytransportation.entity.TransportationPlanEntity;
import railwaytransportation.railwaytransportation.enums.CargoType;
import railwaytransportation.railwaytransportation.enums.ContractStatus;
import railwaytransportation.railwaytransportation.manager.ClientManager;
import railwaytransportation.railwaytransportation.manager.ContractManager;
import railwaytransportation.railwaytransportation.manager.StationManager;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;

public class ManagerController {

    @FXML private TableView<ClientEntity> clientTable;
    @FXML private TableColumn<ClientEntity, String> clientNameCol, clientEmailCol, clientPhoneCol;

    @FXML private TableView<ContractEntity> contractTable;
    @FXML private TableColumn<ContractEntity, Integer> contIdCol;
    @FXML private TableColumn<ContractEntity, CargoType> contCargoCol;
    @FXML private TableColumn<ContractEntity, java.util.Date> contDateCol;
    @FXML private TableColumn<ContractEntity, Double> contPriceCol;
    @FXML private TableColumn<ContractEntity, ContractStatus> contStatusCol;
    @FXML private TableColumn<ContractEntity, Void> contActionCol;

    @FXML private ComboBox<CargoType> filterCargoType;
    @FXML private ComboBox<ContractStatus> filterContractStatus;

    @FXML private TextField newClientName, newClientEmail, newClientPhone;
    @FXML private TitledPane clientFormPane, contractFormPane;

    @FXML private ComboBox<ClientEntity> newContClient;
    @FXML private ComboBox<CargoType> newContCargoType;
    @FXML private ComboBox<StationEntity> newContFromStation, newContToStation;
    @FXML private ComboBox<ContractStatus> newContStatus;
    @FXML private TextField newContWeight, newContVolume, newContPrice;
    @FXML private DatePicker newContDate, newContDeliveryDate;

    private final ClientManager clientManager = new ClientManager();
    private final ContractManager contractManager = new ContractManager();
    private final StationManager stationManager = new StationManager();

    private final ObservableList<ClientEntity> clientList = FXCollections.observableArrayList();
    private final ObservableList<ContractEntity> contractList = FXCollections.observableArrayList();
    private ContractEntity contractToEdit = null;

    @FXML
    public void initialize() {
        try {
            clientNameCol.setCellValueFactory(new PropertyValueFactory<>("name"));
            clientEmailCol.setCellValueFactory(new PropertyValueFactory<>("email"));
            clientPhoneCol.setCellValueFactory(new PropertyValueFactory<>("phone"));

            contIdCol.setCellValueFactory(new PropertyValueFactory<>("id"));
            contCargoCol.setCellValueFactory(new PropertyValueFactory<>("cargoType"));
            contDateCol.setCellValueFactory(new PropertyValueFactory<>("creationDate"));
            contPriceCol.setCellValueFactory(new PropertyValueFactory<>("price"));
            contStatusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

            contActionCol.setCellFactory(column -> new TableCell<>() {
                private final Button editBtn = new Button("Редагувати");
                private final Button viewBtn = new Button("Переглянути");
                private final HBox container = new HBox(5, editBtn, viewBtn);
                {
                    editBtn.setOnAction(e -> prepareEditForm(getTableView().getItems().get(getIndex())));
                    viewBtn.setOnAction(e -> showContractDetails(getTableView().getItems().get(getIndex())));
                }
                @Override protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : container);
                }
            });

            setupComboBoxes();
            refreshClientTable();
            refreshContractTable();
        } catch (Exception e) {
            ControllerUtils.showError("Помилка ініціалізації", e.getMessage());
        }
    }

    private void setupComboBoxes() {
        newContCargoType.setItems(FXCollections.observableArrayList(CargoType.values()));
        filterCargoType.setItems(FXCollections.observableArrayList(CargoType.values()));

        List<StationEntity> stations = stationManager.getAllStations();
        newContFromStation.setItems(FXCollections.observableArrayList(stations));
        newContToStation.setItems(FXCollections.observableArrayList(stations));

        newContStatus.setItems(FXCollections.observableArrayList(ContractStatus.values()));
        filterContractStatus.setItems(FXCollections.observableArrayList(ContractStatus.values()));

        newContClient.setItems(clientList);

        filterCargoType.setOnMouseClicked(e -> { if(e.getButton() == MouseButton.SECONDARY) filterCargoType.setValue(null); });
        filterContractStatus.setOnMouseClicked(e -> { if(e.getButton() == MouseButton.SECONDARY) filterContractStatus.setValue(null); });
    }

    @FXML
    void saveContract(ActionEvent event) {
        try {
            if (newContClient.getValue() == null || newContCargoType.getValue() == null ||
                    newContPrice.getText().isEmpty() || newContDate.getValue() == null) {
                ControllerUtils.showError("Помилка", "Заповніть обов'язкові поля!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження",
                    "Зберегти контракт?")) return;

            ContractEntity contract = (contractToEdit != null) ? contractToEdit : new ContractEntity();
            contract.setClient(newContClient.getValue());
            contract.setCargoType(newContCargoType.getValue());
            contract.setWeight(Double.parseDouble(newContWeight.getText()));
            contract.setVolume(Double.parseDouble(newContVolume.getText()));
            contract.setPrice(Double.parseDouble(newContPrice.getText()));
            contract.setStatus(newContStatus.getValue());
            contract.setCreationDate(Date.valueOf(newContDate.getValue()));
            contract.setDeliveryDate(Date.valueOf(newContDeliveryDate.getValue()));

            if (contractToEdit != null) {
                contractManager.updateContract(contract);
            } else {
                StationEntity from = newContFromStation.getValue();
                StationEntity to = newContToStation.getValue();
                if (from == null || to == null) {
                    ControllerUtils.showError("Помилка", "Для нового контракту необхідно вказати станції!");
                    return;
                }
                TransportationPlanEntity plan = new TransportationPlanEntity();
                plan.setDepartureStation(from);
                plan.setDestinationStation(to);
                contractManager.addContract(contract, plan);
            }

            resetContractForm();
            refreshContractTable();
        } catch (NumberFormatException e) {
            ControllerUtils.showError("Помилка валідації", "Некоректний формат чисел у полях Вага/Об'єм/Ціна");
        } catch (Exception e) {
            ControllerUtils.showError("Помилка збереження", e.getMessage());
        }
    }

    private void prepareEditForm(ContractEntity contract) {
        contractToEdit = contract;
        newContClient.setValue(contract.getClient());
        newContCargoType.setValue(contract.getCargoType());
        newContWeight.setText(String.valueOf(contract.getWeight()));
        newContVolume.setText(String.valueOf(contract.getVolume()));
        newContPrice.setText(String.valueOf(contract.getPrice()));
        newContStatus.setValue(contract.getStatus());

        if (contract.getCreationDate() != null) {
            newContDate.setValue(new java.sql.Date(contract.getCreationDate().getTime()).toLocalDate());
        }
        if (contract.getDeliveryDate() != null) {
            newContDeliveryDate.setValue(new java.sql.Date(contract.getDeliveryDate().getTime()).toLocalDate());
        }

        newContFromStation.setDisable(true);
        newContToStation.setDisable(true);
        contractFormPane.setExpanded(true);
        contractFormPane.setText("Редагування контракту №" + contract.getId());
    }

    private void resetContractForm() {
        contractToEdit = null;
        newContWeight.clear();
        newContVolume.clear();
        newContPrice.clear();
        newContDate.setValue(null);
        newContDeliveryDate.setValue(null);
        newContClient.setValue(null);
        newContCargoType.setValue(null);
        newContStatus.setValue(null);
        newContFromStation.setValue(null);
        newContToStation.setValue(null);
        newContFromStation.setDisable(false);
        newContToStation.setDisable(false);
        contractFormPane.setExpanded(false);
        contractFormPane.setText("Додати новий контракт");
    }

    @FXML
    void addClient(ActionEvent event) {
        try {
            String name = newClientName.getText().trim();
            String email = newClientEmail.getText().trim();
            String phone = newClientPhone.getText().trim();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                ControllerUtils.showError("Помилка валідації",
                        "Заповніть обов'язкові поля!");
                return;
            }

            if (!ControllerUtils.showConfirmation("Підтвердження",
                    "Зберегти клієнта?")) {
                return;
            }

            ClientEntity client = new ClientEntity();
            client.setName(name);
            client.setEmail(email);
            client.setPhone(phone);

            clientManager.addClient(client);

            newClientName.clear();
            newClientEmail.clear();
            newClientPhone.clear();
            clientFormPane.setExpanded(false);
            refreshClientTable();
        } catch (Exception e) {
            ControllerUtils.showError("Помилка", e.getMessage());
        }
    }

    @FXML
    void filterContracts(ActionEvent event) {
        ContractEntity filter = new ContractEntity();
        filter.setCargoType(filterCargoType.getValue());
        filter.setStatus(filterContractStatus.getValue());
        contractList.setAll(contractManager.getFilteredContracts(filter));
    }

    private void showContractDetails(ContractEntity contract) {
        Stage stage = new Stage();
        stage.setTitle("Деталі №" + contract.getId());
        stage.initModality(Modality.APPLICATION_MODAL);
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(
                new Label("ІНФОРМАЦІЯ ПРО КОНТРАКТ"),
                new Separator(),
                createDetailLabel("Клієнт:", contract.getClient().getName()),
                createDetailLabel("Вантаж:", contract.getCargoType().toString()),
                createDetailLabel("Вага/Об'єм:", contract.getWeight() + "т / " + contract.getVolume() + "м³"),
                createDetailLabel("Ціна:", contract.getPrice() + " грн"),
                createDetailLabel("Статус:", contract.getStatus().toString()),
                createDetailLabel("Доставка:", contract.getDeliveryDate().toString())
        );
        stage.setScene(new Scene(root, 350, 400));
        stage.show();
    }

    private HBox createDetailLabel(String key, String value) {
        return new HBox(10, new Label(key), new Label(value != null ? value : "-"));
    }

    private void refreshClientTable() {
        clientList.setAll(clientManager.getAllClients());
        clientTable.setItems(clientList);
    }

    private void refreshContractTable() {
        contractList.setAll(contractManager.getAllContracts());
        contractTable.setItems(contractList);
    }

    @FXML
    void handleLogout(ActionEvent event) {
        UserSession.clean();
        ControllerUtils.switchScene(event, "login.fxml");
    }
}