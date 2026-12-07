package org.example.lager.ui;

import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;
import org.example.lager.model.Storage;

/**
 * Farben, Stile und wiederverwendbare UI-Bausteine.
 */
public final class UiTheme {

    public static final String SIDEBAR_BG = "#424242";
    public static final String SIDEBAR_HOVER = "#525252";
    public static final String ACCENT_SLATE = "#7d9098";
    public static final String MAIN_BG = "#efefef";
    public static final String SURFACE_WHITE = "#ffffff";
    public static final String BORDER_DARK = "#333333";
    public static final String TEXT_DARK = "#222222";
    public static final String TEXT_MUTED = "#666666";
    public static final String DANGER_RED = "#d32f2f";

    public static final String NAV_IDLE_STYLE = navStyle("transparent", "#e0e0e0");
    public static final String NAV_HOVER_STYLE = navStyle(SIDEBAR_HOVER, "#ffffff");
    public static final String NAV_ACTIVE_STYLE = navStyle(ACCENT_SLATE, "#ffffff");

    public static final String PRIMARY_BTN_STYLE = buttonStyle(ACCENT_SLATE);
    public static final String DANGER_BTN_STYLE = buttonStyle(DANGER_RED);

    public static final String CARD_STYLE =
            "-fx-background-color: " + SURFACE_WHITE + ";" +
                    "-fx-border-color: " + BORDER_DARK + ";" +
                    "-fx-border-width: 1;" +
                    "-fx-border-radius: 14;" +
                    "-fx-background-radius: 14;";

    private UiTheme() {
    }

    private static String navStyle(String backgroundColor, String textColor) {
        return "-fx-background-color: " + backgroundColor + ";" +
                "-fx-text-fill: " + textColor + ";" +
                "-fx-font-size: 13px;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 8 12 8 12;" +
                "-fx-cursor: hand;";
    }

    private static String buttonStyle(String backgroundColor) {
        return "-fx-background-color: " + backgroundColor + ";" +
                "-fx-text-fill: #ffffff;" +
                "-fx-font-weight: bold;" +
                "-fx-background-radius: 6;" +
                "-fx-padding: 6 14 6 14;" +
                "-fx-cursor: hand;";
    }

    public static Button createPrimaryButton(String text) {
        Button button = new Button(text);
        button.setStyle(PRIMARY_BTN_STYLE);
        return button;
    }

    public static Button createDangerButton(String text) {
        Button button = new Button(text);
        button.setStyle(DANGER_BTN_STYLE);
        return button;
    }

    public static HBox createPageHeader(String titleText) {
        Label title = new Label(titleText);
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + TEXT_DARK + ";");

        HBox header = new HBox(title);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(16, 24, 16, 24));
        header.setStyle(
                "-fx-background-color: " + SURFACE_WHITE + ";" +
                        "-fx-border-color: #d8d8d8;" +
                        "-fx-border-width: 0 0 1 0;"
        );
        return header;
    }

    public static Label createFieldLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-text-fill: " + TEXT_MUTED + "; -fx-font-size: 12px;");
        return label;
    }

    public static ComboBox<Storage> createStorageComboBox(ObservableList<Storage> storages) {
        return new ComboBox<>(storages);
    }

    public static void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
