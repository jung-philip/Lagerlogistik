package org.example.lager.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import org.example.lager.model.Item;
import org.example.lager.model.Storage;

import java.util.List;

public class OverviewView extends VBox {

    private static final String NUMBER_STYLE = "-fx-font-size: 32px; -fx-text-fill: " + UiTheme.TEXT_DARK + ";";
    private static final String WARNING_NUMBER_STYLE =
            "-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: " + UiTheme.DANGER_RED + ";";

    private final Label totalItemsLabel = new Label("0");
    private final Label totalStoragesLabel = new Label("0");
    private final Label belowMinLabel = new Label("0");

    public OverviewView() {
        setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");

        HBox header = UiTheme.createPageHeader("Overview");

        HBox cardsRow = new HBox(24,
                createStatCard("Items", totalItemsLabel),
                createStatCard("Storages", totalStoragesLabel),
                createStatCard("Below MinInventory", belowMinLabel)
        );
        cardsRow.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(24, cardsRow);
        content.setPadding(new Insets(24));
        content.setStyle("-fx-background-color: " + UiTheme.MAIN_BG + ";");
        VBox.setVgrow(content, Priority.ALWAYS);

        getChildren().addAll(header, content);
    }

    public void updateStats(List<Item> items, List<Storage> storages) {
        long belowMinCount = items.stream()
                .filter(Item::isBelowMinInventory)
                .count();

        totalItemsLabel.setText(String.valueOf(items.size()));
        totalStoragesLabel.setText(String.valueOf(storages.size()));
        belowMinLabel.setText(String.valueOf(belowMinCount));

        belowMinLabel.setStyle(belowMinCount > 0 ? WARNING_NUMBER_STYLE : NUMBER_STYLE);
    }

    private VBox createStatCard(String title, Label numberLabel) {
        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: " + UiTheme.TEXT_MUTED + ";");

        numberLabel.setStyle(NUMBER_STYLE);

        VBox card = new VBox(8, titleLabel, numberLabel);
        card.setPadding(new Insets(18, 22, 18, 22));
        card.setPrefWidth(235);
        card.setPrefHeight(115);
        card.setStyle(UiTheme.CARD_STYLE);
        return card;
    }
}
