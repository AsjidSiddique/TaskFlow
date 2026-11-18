package com.taskmanager.gui.view.component;

import com.taskmanager.gui.anim.Animations;
import javafx.animation.FillTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Cursor;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.function.Consumer;

/**
 * Small animated on/off switch with a sliding knob.
 *
 * @author Asjid Siddique (30-C)
 */
public class ToggleSwitch extends StackPane {

    private static final Color OFF = Color.web("#8B8FB5");
    private static final Color ON = Color.web("#7C6CFF");

    private final Rectangle track = new Rectangle(46, 26);
    private final Circle knob = new Circle(10, Color.WHITE);
    private boolean on;
    private Consumer<Boolean> onToggle;

    /**
     * Creates the switch.
     *
     * @param initial true for on
     */
    public ToggleSwitch(boolean initial) {
        track.setArcWidth(26);
        track.setArcHeight(26);
        getChildren().addAll(track, knob);
        setMaxSize(USE_PREF_SIZE, USE_PREF_SIZE);
        setCursor(Cursor.HAND);
        setOn(initial, false);
        setOnMouseClicked(e -> {
            setOn(!on, true);
            if (onToggle != null) {
                onToggle.accept(on);
            }
        });
    }

    /**
     * Sets the state.
     *
     * @param value   true for on
     * @param animate true to animate the knob and colour
     */
    public final void setOn(boolean value, boolean animate) {
        Color from = on ? ON : OFF;
        this.on = value;
        double x = on ? 10 : -10;
        Color to = on ? ON : OFF;
        if (animate) {
            new Timeline(new KeyFrame(Duration.millis(280),
                    new KeyValue(knob.translateXProperty(), x, Animations.BACK_OUT))).play();
            new FillTransition(Duration.millis(220), track, from, to).play();
        } else {
            knob.setTranslateX(x);
            track.setFill(to);
        }
    }

    /**
     * Returns the state.
     *
     * @return true when on
     */
    public boolean isOn() {
        return on;
    }

    /**
     * Registers an action that runs after the user clicked the switch.
     *
     * @param handler receives the new state
     */
    public void setOnToggle(Consumer<Boolean> handler) {
        this.onToggle = handler;
    }
}
