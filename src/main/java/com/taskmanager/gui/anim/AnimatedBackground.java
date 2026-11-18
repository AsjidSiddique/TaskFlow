package com.taskmanager.gui.anim;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;

/**
 * Slowly drifting soft colour blobs behind the whole application. The base gradient comes
 * from the CSS class {@code app-bg}, so it follows the theme.
 *
 * @author Asjid Siddique (30-C)
 */
public class AnimatedBackground extends Pane {

    private final List<Circle> blobs = new ArrayList<>();
    private final List<Color> colors = new ArrayList<>();
    private boolean dark = true;

    /** Creates the background and starts the drifting animation. */
    public AnimatedBackground() {
        getStyleClass().add("app-bg");
        setMouseTransparent(true);

        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(widthProperty());
        clip.heightProperty().bind(heightProperty());
        setClip(clip);

        addBlob("#7C6CFF", 0.18, 0.22, 0.46, 160, 90, 17);
        addBlob("#FF5CAA", 0.86, 0.18, 0.36, -140, 120, 21);
        addBlob("#2DD4D0", 0.70, 0.90, 0.42, -120, -110, 19);
        addBlob("#4F8CFF", 0.08, 0.86, 0.34, 130, -90, 23);
        applyTheme(true);
    }

    private void addBlob(String hex, double fx, double fy, double radiusFactor,
                         double driftX, double driftY, double seconds) {
        Circle blob = new Circle();
        blob.centerXProperty().bind(widthProperty().multiply(fx));
        blob.centerYProperty().bind(heightProperty().multiply(fy));
        blob.radiusProperty().bind(Bindings.min(widthProperty(), heightProperty()).multiply(radiusFactor));
        blobs.add(blob);
        colors.add(Color.web(hex));
        getChildren().add(blob);

        Timeline drift = new Timeline(new KeyFrame(Duration.seconds(seconds),
                new KeyValue(blob.translateXProperty(), driftX, Interpolator.EASE_BOTH),
                new KeyValue(blob.translateYProperty(), driftY, Interpolator.EASE_BOTH)));
        drift.setAutoReverse(true);
        drift.setCycleCount(Timeline.INDEFINITE);
        drift.play();
    }

    /**
     * Adjusts the blob strength to the theme.
     *
     * @param darkTheme true for the dark theme (stronger glow), false for the light theme
     */
    public final void applyTheme(boolean darkTheme) {
        this.dark = darkTheme;
        double alpha = dark ? 0.34 : 0.30;
        for (int i = 0; i < blobs.size(); i++) {
            Color c = colors.get(i);
            blobs.get(i).setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                    new Stop(0, Color.color(c.getRed(), c.getGreen(), c.getBlue(), alpha)),
                    new Stop(1, Color.color(c.getRed(), c.getGreen(), c.getBlue(), 0))));
        }
    }

    /**
     * Tells whether the dark variant is active.
     *
     * @return true for the dark theme
     */
    public boolean isDark() {
        return dark;
    }
}
