package com.taskmanager.gui.view.component;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.StatusStyle;
import com.taskmanager.model.TaskModels.TaskStatus;
import javafx.animation.FillTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Three-way switch for Pending, In Progress and Completed. A coloured pill slides
 * under the selected label and changes colour with the status.
 *
 * @author Asjid Siddique (30-C)
 */
public class SegmentedStatusControl extends StackPane {

    private final ObjectProperty<TaskStatus> status = new SimpleObjectProperty<>();
    private final double chipWidth;
    private final Rectangle highlight;
    private final List<Label> chips = new ArrayList<>();
    private Consumer<TaskStatus> onUserSelect;
    private Color currentFill;

    /**
     * Creates the control.
     *
     * @param initial    the selected status
     * @param chipWidth  width of each of the three segments
     * @param chipHeight height of the segments
     */
    public SegmentedStatusControl(TaskStatus initial, double chipWidth, double chipHeight) {
        this.chipWidth = chipWidth;
        getStyleClass().add("segmented");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(3));
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);

        highlight = new Rectangle(chipWidth, chipHeight);
        highlight.setArcWidth(chipHeight);
        highlight.setArcHeight(chipHeight);

        HBox row = new HBox();
        for (TaskStatus s : TaskStatus.values()) {
            Label chip = new Label(s.getLabel());
            chip.getStyleClass().add("seg-chip");
            chip.setAlignment(Pos.CENTER);
            chip.setPrefSize(chipWidth, chipHeight);
            chip.setMinSize(chipWidth, chipHeight);
            chip.setCursor(Cursor.HAND);
            chip.setOnMouseClicked(e -> {
                if (status.get() != s) {
                    setStatus(s, true);
                    if (onUserSelect != null) {
                        onUserSelect.accept(s);
                    }
                }
            });
            chips.add(chip);
            row.getChildren().add(chip);
        }
        getChildren().addAll(highlight, row);
        setStatus(initial, false);
    }

    /**
     * Selects a status.
     *
     * @param newStatus the status to select
     * @param animate   true to slide the pill, false to jump
     */
    public final void setStatus(TaskStatus newStatus, boolean animate) {
        status.set(newStatus);
        int index = newStatus.ordinal();
        for (int i = 0; i < chips.size(); i++) {
            Label chip = chips.get(i);
            chip.getStyleClass().remove("seg-chip-selected");
            if (i == index) {
                chip.getStyleClass().add("seg-chip-selected");
            }
        }
        Color target = StatusStyle.color(newStatus);
        double x = index * chipWidth;
        if (animate) {
            new Timeline(new KeyFrame(Duration.millis(320),
                    new KeyValue(highlight.translateXProperty(), x, Animations.BACK_OUT))).play();
            new FillTransition(Duration.millis(260), highlight, currentFill, target).play();
        } else {
            highlight.setTranslateX(x);
            highlight.setFill(target);
        }
        currentFill = target;
    }

    /**
     * Returns the selected status.
     *
     * @return the status
     */
    public TaskStatus getStatus() {
        return status.get();
    }

    /**
     * Returns the status property.
     *
     * @return the property
     */
    public ObjectProperty<TaskStatus> statusProperty() {
        return status;
    }

    /**
     * Registers an action that runs only when the user clicks a segment, not when the
     * status is set from code.
     *
     * @param handler receives the clicked status
     */
    public void setOnUserSelect(Consumer<TaskStatus> handler) {
        this.onUserSelect = handler;
    }
}
