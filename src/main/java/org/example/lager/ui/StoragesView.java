package org.example.lager.ui;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.lager.model.Storage;
import org.example.lager.repository.StorageRepository;

import java.util.List;

public class StoragesView extends VBox {

    private final StorageRepository storageRepository;
    private final Runnable onDataChanged;

    private final ObservableList<Storage> storageList = FXCollections.observableArrayList();
    private final TableView<Storage> table = new TableView<>(storageList);

    private final TextField newNameField = new TextField();
    private final TextField newLocationField = new TextField();

    private final TextField editNameField = new TextField();
    private final TextField editLocationField = new TextField();
    private Storage storageInEditor;

    public StoragesView(StorageRepository storageRepository, Runnable onDataChanged) {
        this.storageRepository = storageRepository;
        this.onDataChanged = onDataChanged;

        setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");

        configureTable();
        VBox content = new VBox(14, createAddStorageForm(), table, createEditStorageBar());
        content.setPadding(new Insets(20, 24, 20, 24));
        content.setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(UiTheme.createPageHeader("Storages"), content);
    }

    public void setStorages(List<Storage> storages) {
        storageList.setAll(storages);
    }

    private HBox createAddStorageForm() {
        newNameField.setPromptText("Storage Name");
        newLocationField.setPromptText("Location");

        Button addButton = UiTheme.createPrimaryButton("Add Storage");
        addButton.setOnAction(e -> handleAddStorage());

        HBox row = new HBox(8, newNameField, newLocationField, addButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void handleAddStorage() {
        String name = newNameField.getText().trim();
        String location = newLocationField.getText().trim();
        if (name.isEmpty() || location.isEmpty()) {
            UiTheme.showInfo("Validation Error", "Please enter both name and location.");
            return;
        }

        Storage newStorage = new Storage(location, name);
        if (storageRepository.insert(newStorage)) {
            newNameField.clear();
            newLocationField.clear();
            onDataChanged.run();
        }
    }

    private void configureTable() {
        table.setStyle("-fx-background-color: transparent; -fx-table-cell-border-color: transparent;");
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Storage, Number> idColumn = new TableColumn<>("ID");
        idColumn.setPrefWidth(65);
        idColumn.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()));

        TableColumn<Storage, String> nameColumn = new TableColumn<>("Name");
        nameColumn.setPrefWidth(220);
        nameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Storage, String> locationColumn = new TableColumn<>("Location");
        locationColumn.setPrefWidth(280);
        locationColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getLocation()));

        table.getColumns().addAll(idColumn, nameColumn, locationColumn, createEditColumn());

        table.getSelectionModel().selectedItemProperty().addListener((observable, oldSelection, newSelection) -> {
            if (newSelection != null) {
                loadIntoEditor(newSelection);
            }
        });
    }

    private TableColumn<Storage, Void> createEditColumn() {
        TableColumn<Storage, Void> column = new TableColumn<>("Action");
        column.setPrefWidth(110);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = UiTheme.createPrimaryButton("Edit");

            {
                editButton.setOnAction(e -> loadIntoEditor(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void unused, boolean empty) {
                super.updateItem(unused, empty);
                setGraphic(empty ? null : editButton);
            }
        });
        return column;
    }

    private HBox createEditStorageBar() {
        editNameField.setPromptText("Name");
        editLocationField.setPromptText("Location");

        Button saveButton = UiTheme.createPrimaryButton("Save Changes");
        saveButton.setOnAction(e -> handleSaveChanges());

        Button deleteButton = UiTheme.createDangerButton("Delete Storage");
        deleteButton.setOnAction(e -> handleDeleteStorage());

        HBox bar = new HBox(8, new Label("Edit Storage:"), editNameField, editLocationField, saveButton, deleteButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void loadIntoEditor(Storage storage) {
        this.storageInEditor = storage;
        editNameField.setText(storage.getName());
        editLocationField.setText(storage.getLocation());
    }

    private void handleSaveChanges() {
        if (storageInEditor == null) {
            UiTheme.showInfo("Selection", "Select a storage to edit.");
            return;
        }

        String name = editNameField.getText().trim();
        String location = editLocationField.getText().trim();
        if (name.isEmpty() || location.isEmpty()) {
            UiTheme.showInfo("Validation Error", "Name and location cannot be empty.");
            return;
        }

        storageInEditor.setName(name);
        storageInEditor.setLocation(location);
        if (storageRepository.update(storageInEditor)) {
            onDataChanged.run();
        }
    }

    private void handleDeleteStorage() {
        if (storageInEditor == null) {
            UiTheme.showInfo("Selection", "Select a storage to delete.");
            return;
        }

        if (storageRepository.delete(storageInEditor.getId())) {
            storageInEditor = null;
            editNameField.clear();
            editLocationField.clear();
            onDataChanged.run();
        }
    }
}
