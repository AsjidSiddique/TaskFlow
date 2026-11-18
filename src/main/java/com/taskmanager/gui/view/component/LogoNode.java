package com.taskmanager.gui.view.component;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

/**
 * The application logo: a gradient rounded square with a white check mark.
 *
 * @author Asjid Siddique (30-C)
 */
public class LogoNode extends StackPane {

    private final Polyline check;
    private final double dashLength;

    /**
     * Creates the logo.
     *
     * @param size width and height in pixels
     */
    public LogoNode(double size) {
        Rectangle badge = new Rectangle(size, size);
        badge.setArcWidth(size * 0.30);
        badge.setArcHeight(size * 0.30);
        badge.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#7C6CFF")), new Stop(1, Color.web("#C04DFF"))));
        badge.setEffect(new DropShadow(size * 0.35, 0, size * 0.12, Color.web("#7C6CFF", 0.55)));

        check = new Polyline(size * 0.27, size * 0.53, size * 0.43, size * 0.69, size * 0.74, size * 0.34);
        check.setStroke(Color.WHITE);
        check.setStrokeWidth(size * 0.11);
        check.setStrokeLineCap(StrokeLineCap.ROUND);
        check.setStrokeLineJoin(StrokeLineJoin.ROUND);
        dashLength = size * 0.95;
        check.getStrokeDashArray().addAll(dashLength, dashLength);

        Rectangle space = new Rectangle(size, size, Color.TRANSPARENT);
        javafx.scene.Group art = new javafx.scene.Group(space, check);
        getChildren().addAll(badge, art);
        setMaxSize(size, size);
        setMinSize(size, size);
    }

    /**
     * Draws the check mark stroke by stroke.
     *
     * @param delayMs delay before drawing starts
     */
    public void playDrawCheck(double delayMs) {
        check.setStrokeDashOffset(dashLength);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(650),
                new KeyValue(check.strokeDashOffsetProperty(), 0, Interpolator.EASE_BOTH)));
        t.setDelay(Duration.millis(delayMs));
        t.play();
    }

    /** Shows the check mark fully drawn. */
    public void showCheck() {
        check.setStrokeDashOffset(0);
    }
}
