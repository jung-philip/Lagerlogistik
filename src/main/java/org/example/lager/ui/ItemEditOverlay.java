package org.example.lager.ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.lager.model.Item;
import org.example.lager.model.Storage;
import org.example.lager.repository.ItemRepository;

import java.util.List;

public class ItemEditOverlay extends StackPane {

    private final ItemRepository itemRepository;
    private final Runnable onSaved;

    private final ObservableList<Storage> storageList = FXCollections.observableArrayList();

    private final Label titleLabel = new Label();
    private final TextField nameInput = new TextField();
    private final TextField quantityInput = new TextField();
    private final TextField minInventoryInput = new TextField();
    private final ComboBox<Storage> storageCombo = UiTheme.createStorageComboBox(storageList);

    private Item editedItem;

    public ItemEditOverlay(ItemRepository itemRepository, Runnable onSaved) {
        this.itemRepository = itemRepository;
        this.onSaved = onSaved;

        setVisible(false);
        setStyle("-fx-background-color: rgba(0, 0, 0, 0.45);");

        setOnMouseClicked(e -> {
            if (e.getTarget() == this) {
                close();
            }
        });

        VBox modalCard = createModalCard();
        getChildren().setAll(modalCard);
        StackPane.setAlignment(modalCard, Pos.CENTER);
    }

    public void setStorages(List<Storage> storages) {
        storageList.setAll(storages);
    }

    public void open(Item item, boolean focusQuantity) {
        if (item == null) {
            return;
        }
        editedItem = item;

        titleLabel.setText("Edit Item #" + item.getId());
        nameInput.setText(item.getName());
        quantityInput.setText(String.valueOf(item.getQuantity()));
        minInventoryInput.setText(String.valueOf(item.getMinInventory()));
        storageCombo.setValue(findStorageInList(item.getStorage()));

        setVisible(true);

        if (focusQuantity) {
            quantityInput.requestFocus();
            quantityInput.selectAll();
        }
    }

    public void close() {
        setVisible(false);
        editedItem = null;
    }

    private VBox createModalCard() {
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: " + UiTheme.TEXT_DARK + ";");

        VBox card = new VBox(
                10,
                titleLabel,
                UiTheme.createFieldLabel("Name"), nameInput,
                UiTheme.createFieldLabel("Stock (Quantity)"), createQuantityRow(),
                UiTheme.createFieldLabel("MinInventory"), minInventoryInput,
                UiTheme.createFieldLabel("Storage"), storageCombo,
                createButtonRow()
        );
        card.setMaxWidth(420);
        card.setPadding(new Insets(22));
        card.setStyle(UiTheme.CARD_STYLE);
        return card;
    }

    private HBox createQuantityRow() {
        quantityInput.setPrefWidth(110);

        Button minusButton = new Button("-1");
        minusButton.setOnAction(e -> changeQuantityBy(-1));

        Button plusButton = new Button("+1");
        plusButton.setOnAction(e -> changeQuantityBy(+1));

        HBox row = new HBox(8, quantityInput, minusButton, plusButton);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private HBox createButtonRow() {
        Button cancelButton = new Button("Cancel");
        cancelButton.setOnAction(e -> close());

        Button saveButton = UiTheme.createPrimaryButton("Save");
        saveButton.setOnAction(e -> handleSave());

        HBox row = new HBox(10, cancelButton, saveButton);
        row.setAlignment(Pos.CENTER_RIGHT);
        return row;
    }

    private void changeQuantityBy(int delta) {
        int newQuantity = Math.max(0, parseIntOrZero(quantityInput.getText()) + delta);
        quantityInput.setText(String.valueOf(newQuantity));
    }

    private void handleSave() {
        String name = nameInput.getText().trim();
        if (name.isEmpty()) {
            UiTheme.showInfo("Validation Error", "Name cannot be empty.");
            return;
        }

        int quantity;
        int minInventory;
        try {
            quantity = Integer.parseInt(quantityInput.getText().trim());
            minInventory = Integer.parseInt(minInventoryInput.getText().trim());
        } catch (NumberFormatException ex) {
            UiTheme.showInfo("Input Error", "Stock and MinInventory must be valid integers.");
            return;
        }

        editedItem.setName(name);
        editedItem.setQuantity(quantity);
        editedItem.setMinInventory(minInventory);
        editedItem.setStorage(storageCombo.getValue());

        if (itemRepository.update(editedItem)) {
            close();
            onSaved.run();
        } else {
            UiTheme.showInfo("Database Error", "Could not update item.");
        }
    }

    private Storage findStorageInList(Storage storage) {
        if (storage == null) {
            return null;
        }
        return storageList.stream()
                .filter(s -> s.getId() == storage.getId())
                .findFirst()
                .orElse(null);
    }

    private int parseIntOrZero(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}
