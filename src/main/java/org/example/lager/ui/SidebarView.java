package org.example.lager.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

public class SidebarView extends VBox {

    public enum Page {
        OVERVIEW,
        ITEMS,
        STORAGES
    }

    private final Map<Page, Button> navButtons = new EnumMap<>(Page.class);
    private Page activePage = Page.OVERVIEW;

    public SidebarView(Consumer<Page> onNavigate) {
        super(8);
        setPrefWidth(200);
        setPadding(new Insets(18, 14, 18, 14));
        setStyle("-fx-background-color: " + UiTheme.SIDEBAR_BG + ";");

        Label brandLabel = new Label("Logistics App");
        brandLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");
        HBox brandHeader = new HBox(brandLabel);
        brandHeader.setPadding(new Insets(0, 0, 14, 4));

        Label sectionLabel = new Label("LOGISTICS");
        sectionLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #bdbdbd;");
        sectionLabel.setPadding(new Insets(8, 0, 2, 6));

        navButtons.put(Page.OVERVIEW, createNavButton("Overview", Page.OVERVIEW, onNavigate));
        navButtons.put(Page.ITEMS, createNavButton("Items", Page.ITEMS, onNavigate));
        navButtons.put(Page.STORAGES, createNavButton("Storages", Page.STORAGES, onNavigate));

        getChildren().addAll(brandHeader, sectionLabel);
        getChildren().addAll(navButtons.values());
        setActivePage(Page.OVERVIEW);
    }

    public void setActivePage(Page page) {
        this.activePage = page;
        navButtons.forEach((buttonPage, button) ->
                button.setStyle(buttonPage == page ? UiTheme.NAV_ACTIVE_STYLE : UiTheme.NAV_IDLE_STYLE));
    }

    private Button createNavButton(String text, Page targetPage, Consumer<Page> onNavigate) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(UiTheme.NAV_IDLE_STYLE);

        button.setOnAction(e -> onNavigate.accept(targetPage));

        button.setOnMouseEntered(e -> {
            if (activePage != targetPage) {
                button.setStyle(UiTheme.NAV_HOVER_STYLE);
            }
        });
        button.setOnMouseExited(e -> setActivePage(activePage));
        return button;
    }
}
