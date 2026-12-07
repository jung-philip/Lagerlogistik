package org.example.lager.ui;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.example.lager.model.Item;
import org.example.lager.model.Storage;
import org.example.lager.repository.ItemRepository;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class ItemsView extends VBox {

    private final ItemRepository itemRepository;
    private final Runnable onDataChanged;
    private final BiConsumer<Item, Boolean> onOpenItemOverlay;

    private final ObservableList<Item> itemList = FXCollections.observableArrayList();
    private final ObservableList<Storage> storageList = FXCollections.observableArrayList();

    private final Map<Integer, BooleanProperty> checkedByItemId = new HashMap<>();

    private final Label itemCountLabel = new Label("Total Items: 0");

    private final TextField nameField = new TextField();
    private final TextField quantityField = new TextField();
    private final TextField minInventoryField = new TextField();
    private final ComboBox<Storage> storageCombo = UiTheme.createStorageComboBox(storageList);

    private final ComboBox<Storage> bulkStorageCombo = UiTheme.createStorageComboBox(storageList);

    public ItemsView(ItemRepository itemRepository,
                     Runnable onDataChanged,
                     BiConsumer<Item, Boolean> onOpenItemOverlay) {
        this.itemRepository = itemRepository;
        this.onDataChanged = onDataChanged;
        this.onOpenItemOverlay = onOpenItemOverlay;

        setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");

        VBox content = new VBox(14,
                createInfoBar(),
                createAddItemForm(),
                createItemTable(),
                createBulkActionsBar()
        );
        content.setPadding(new Insets(20, 24, 20, 24));
        content.setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(UiTheme.createPageHeader("Items"), content);
    }

    public void setData(List<Item> items, List<Storage> storages) {
        itemList.setAll(items);
        storageList.setAll(storages);
        itemCountLabel.setText("Total Items: " + items.size());
    }

    private HBox createInfoBar() {
        itemCountLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + UiTheme.TEXT_DARK + ";");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox infoBar = new HBox(12, spacer, itemCountLabel);
        infoBar.setAlignment(Pos.CENTER_LEFT);
        return infoBar;
    }

    private HBox createAddItemForm() {
        nameField.setPromptText("Name");
        nameField.setPrefWidth(175);

        quantityField.setPromptText("Quantity");
        quantityField.setPrefWidth(95);

        minInventoryField.setPromptText("MinInventory");
        minInventoryField.setPrefWidth(115);

        storageCombo.setPromptText("Storage");

        Button addButton = UiTheme.createPrimaryButton("Add Item");
        addButton.setOnAction(e -> handleAddItem());

        HBox form = new HBox(8, nameField, quantityField, minInventoryField, storageCombo, addButton);
        form.setAlignment(Pos.CENTER_LEFT);
        return form;
    }

    private void handleAddItem() {
        String name = nameField.getText().trim();
        if (name.isEmpty()) {
            UiTheme.showInfo("Validation Error", "Please enter an item name.");
            return;
        }

        int quantity;
        int minInventory;
        try {
            quantity = Integer.parseInt(quantityField.getText().trim());
            minInventory = Integer.parseInt(minInventoryField.getText().trim());
        } catch (NumberFormatException ex) {
            UiTheme.showInfo("Input Error", "Quantity and MinInventory must be valid integers.");
            return;
        }

        Item newItem = new Item(name, quantity, storageCombo.getValue(), minInventory);

        if (itemRepository.insert(newItem)) {
            clearAddItemForm();
            onDataChanged.run();
        } else {
            UiTheme.showInfo("Database Error", "Could not insert item.");
        }
    }

    private void clearAddItemForm() {
        nameField.clear();
        quantityField.clear();
        minInventoryField.clear();
        storageCombo.getSelectionModel().clearSelection();
    }

    private TableView<Item> createItemTable() {
        TableView<Item> table = new TableView<>(itemList);
        table.setEditable(true);
        table.setStyle("-fx-background-color: transparent; -fx-table-cell-border-color: transparent;");
        VBox.setVgrow(table, Priority.ALWAYS);

        table.getColumns().addAll(
                createSelectColumn(),
                createIdColumn(),
                createNameColumn(),
                createQuantityColumn(),
                createMinInventoryColumn(),
                createStorageColumn(),
                createEditColumn()
        );
        table.setRowFactory(tableView -> createClickableRow());
        return table;
    }

    private TableColumn<Item, Boolean> createSelectColumn() {
        TableColumn<Item, Boolean> column = new TableColumn<>("Select");
        column.setPrefWidth(65);
        column.setCellValueFactory(cell -> getCheckedProperty(cell.getValue().getId()));
        column.setCellFactory(CheckBoxTableCell.forTableColumn(column));
        return column;
    }

    private TableColumn<Item, Number> createIdColumn() {
        TableColumn<Item, Number> column = new TableColumn<>("ID");
        column.setPrefWidth(60);
        column.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getId()));
        return column;
    }

    private TableColumn<Item, String> createNameColumn() {
        TableColumn<Item, String> column = new TableColumn<>("Name");
        column.setPrefWidth(200);
        column.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));
        return column;
    }

    private TableColumn<Item, Number> createQuantityColumn() {
        TableColumn<Item, Number> column = new TableColumn<>("Quantity");
        column.setPrefWidth(95);
        column.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getQuantity()));
        column.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);

                Item item = (getTableRow() == null) ? null : getTableRow().getItem();
                if (empty || value == null || item == null) {
                    setText(null);
                    setStyle("");
                    return;
                }

                setText(String.valueOf(value.intValue()));
                if (item.isBelowMinInventory()) {
                    setStyle("-fx-text-fill: " + UiTheme.DANGER_RED + "; -fx-font-weight: bold;");
                } else {
                    setStyle("-fx-text-fill: " + UiTheme.TEXT_DARK + ";");
                }
            }
        });
        return column;
    }

    private TableColumn<Item, Number> createMinInventoryColumn() {
        TableColumn<Item, Number> column = new TableColumn<>("MinInventory");
        column.setPrefWidth(115);
        column.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getMinInventory()));
        return column;
    }

    private TableColumn<Item, String> createStorageColumn() {
        TableColumn<Item, String> column = new TableColumn<>("Storage");
        column.setPrefWidth(210);
        column.setCellValueFactory(cell -> {
            Storage storage = cell.getValue().getStorage();
            String text = (storage != null) ? storage.getDisplayName() : "Unassigned";
            return new SimpleStringProperty(text);
        });
        return column;
    }

    private TableColumn<Item, Void> createEditColumn() {
        TableColumn<Item, Void> column = new TableColumn<>("Edit");
        column.setPrefWidth(90);
        column.setCellFactory(col -> new TableCell<>() {
            private final Button editButton = UiTheme.createPrimaryButton("Edit");

            {
                editButton.setOnAction(e -> {
                    Item item = getTableView().getItems().get(getIndex());
                    onOpenItemOverlay.accept(item, false);
                });
            }

            @Override
            protected void updateItem(Void unused, boolean empty) {
                super.updateItem(unused, empty);
                setGraphic(empty ? null : editButton);
            }
        });
        return column;
    }

    private TableRow<Item> createClickableRow() {
        TableRow<Item> row = new TableRow<>() {
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setStyle("-fx-background-color: transparent;");
                } else if (!isSelected()) {
                    setStyle("-fx-background-color: " + UiTheme.MAIN_BG + "; -fx-border-color: #e2e2e2; -fx-border-width: 0 0 1 0;");
                }
            }
        };

        row.setOnMouseClicked(event -> {
            if (!row.isEmpty() && event.getClickCount() == 1) {
                onOpenItemOverlay.accept(row.getItem(), true);
            }
        });
        return row;
    }

    private HBox createBulkActionsBar() {
        bulkStorageCombo.setPromptText("New Storage");

        Button changeStorageButton = UiTheme.createPrimaryButton("Change Storage");
        changeStorageButton.setOnAction(e -> handleChangeStorageOfChecked());

        Button deleteCheckedButton = UiTheme.createDangerButton("Delete Selected");
        deleteCheckedButton.setOnAction(e -> handleDeleteChecked());

        HBox bar = new HBox(10, new Label("Selected items:"), bulkStorageCombo, changeStorageButton, deleteCheckedButton);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void handleChangeStorageOfChecked() {
        List<Item> checkedItems = getCheckedItems();
        if (checkedItems.isEmpty()) {
            UiTheme.showInfo("Selection", "Please check at least one item.");
            return;
        }

        Storage targetStorage = bulkStorageCombo.getValue();
        for (Item item : checkedItems) {
            item.setStorage(targetStorage);
            itemRepository.update(item);
        }
        clearChecks();
        onDataChanged.run();
    }

    private void handleDeleteChecked() {
        List<Item> checkedItems = getCheckedItems();
        if (checkedItems.isEmpty()) {
            UiTheme.showInfo("Selection", "Please check at least one item.");
            return;
        }

        for (Item item : checkedItems) {
            itemRepository.delete(item.getId());
        }
        clearChecks();
        onDataChanged.run();
    }

    private BooleanProperty getCheckedProperty(int itemId) {
        return checkedByItemId.computeIfAbsent(itemId, id -> new SimpleBooleanProperty(false));
    }

    private List<Item> getCheckedItems() {
        return itemList.stream()
                .filter(item -> getCheckedProperty(item.getId()).get())
                .toList();
    }

    private void clearChecks() {
        checkedByItemId.values().forEach(checked -> checked.set(false));
    }
}
