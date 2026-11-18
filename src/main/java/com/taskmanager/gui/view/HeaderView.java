package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * Top bar of the content area: page title, search box and the New Task button.
 *
 * @author Asjid Siddique (30-C)
 */
public class HeaderView extends VBox {

    private static final PseudoClass FOCUSED_WITHIN = PseudoClass.getPseudoClass("focused-within");

    private final Label title = new Label("All Tasks");
    private final Label subtitle = new Label();
    private final TextField search = new TextField();
    private final HBox searchBox = new HBox(10);
    private final Button clear = new Button();
    private final HBox topRow = new HBox(16);
    private final Region spacer = new Region();
    private final Button newTask = new Button("New Task");
    private boolean stacked;

    /**
     * Creates the header.
     *
     * @param onSearch  receives the search text (after a short pause while typing)
     * @param onNew     called when the New Task button is pressed
     * @param filterBar the filter lists shown below the title
     */
    public HeaderView(Consumer<String> onSearch, Runnable onNew, FilterBar filterBar) {
        setSpacing(12);
        setPadding(new Insets(24, 30, 10, 30));

        title.getStyleClass().add("h1");
        title.setMinWidth(0);
        subtitle.getStyleClass().add("muted");
        subtitle.setMinWidth(0);
        VBox texts = new VBox(2, title, subtitle);
        texts.setMinWidth(0);
        HBox.setHgrow(texts, Priority.SOMETIMES);

        HBox.setHgrow(spacer, Priority.ALWAYS);

        search.setPromptText("Search tasks...");
        search.getStyleClass().add("search-field");
        HBox.setHgrow(search, Priority.ALWAYS);
        clear.setGraphic(Icons.vector(IconKind.CLOSE, 12, null));
        clear.getStyleClass().add("icon-btn");
        clear.setFocusTraversable(false);
        clear.setOpacity(0);
        clear.setMouseTransparent(true);
        clear.setOnAction(e -> {
            search.clear();
            search.requestFocus();
        });
        searchBox.getStyleClass().add("search-box");
        searchBox.setAlignment(Pos.CENTER_LEFT);
        searchBox.setPadding(new Insets(0, 8, 0, 14));
        searchBox.setMinWidth(150);
        searchBox.setPrefWidth(260);
        searchBox.setMaxWidth(420);
        searchBox.getChildren().addAll(Icons.create(IconKind.SEARCH, 18, null), search, clear);

        search.focusedProperty().addListener((o, was, focused) -> {
            searchBox.pseudoClassStateChanged(FOCUSED_WITHIN, focused);
            if (!stacked) {
                animateSearchWidth(focused || !search.getText().isEmpty() ? 340 : 260);
            }
        });

        PauseTransition debounce = new PauseTransition(Duration.millis(180));
        debounce.setOnFinished(e -> onSearch.accept(search.getText()));
        search.textProperty().addListener((o, a, text) -> {
            boolean has = !text.isEmpty();
            new Timeline(new KeyFrame(Duration.millis(160),
                    new KeyValue(clear.opacityProperty(), has ? 1 : 0))).play();
            clear.setMouseTransparent(!has);
            debounce.playFromStart();
        });

        newTask.setGraphic(Icons.vector(IconKind.ADD, 18, Color.WHITE));
        newTask.setGraphicTextGap(8);
        newTask.setMinWidth(Region.USE_PREF_SIZE);
        newTask.getStyleClass().add("btn-primary");
        newTask.setOnAction(e -> onNew.run());
        newTask.setTooltip(new Tooltip("Ctrl + N"));
        Animations.hoverScale(newTask, 1.06);

        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.getChildren().addAll(texts, spacer, searchBox, newTask);
        getChildren().addAll(topRow, filterBar);
    }

    private void animateSearchWidth(double width) {
        new Timeline(new KeyFrame(Duration.millis(320),
                new KeyValue(searchBox.prefWidthProperty(), width, Animations.EASE_OUT))).play();
    }

    /**
     * Switches between one row (search beside the title) and two rows (search under the title).
     *
     * @param narrow true for small windows
     */
    public void setStacked(boolean narrow) {
        if (narrow == stacked) {
            return;
        }
        stacked = narrow;
        if (narrow) {
            topRow.getChildren().remove(searchBox);
            searchBox.setMaxWidth(Double.MAX_VALUE);
            searchBox.setPrefWidth(Region.USE_COMPUTED_SIZE);
            getChildren().add(1, searchBox);
            setPadding(new Insets(16, 16, 8, 16));
        } else {
            getChildren().remove(searchBox);
            searchBox.setMaxWidth(420);
            searchBox.setPrefWidth(260);
            topRow.getChildren().add(2, searchBox);
            setPadding(new Insets(24, 30, 10, 30));
        }
    }

    /**
     * Shows the title of the current list.
     *
     * @param text the title
     */
    public void setTitle(String text) {
        if (!text.equals(title.getText())) {
            title.setText(text);
            Animations.riseIn(title, 10, 320, 0);
        }
    }

    /**
     * Shows the line below the title.
     *
     * @param text the date and task count
     */
    public void setSubtitle(String text) {
        subtitle.setText(text);
    }

    /** Moves the cursor into the search field. */
    public void focusSearch() {
        search.requestFocus();
        search.selectAll();
    }
}
