package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.Animations;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.util.Duration;

/**
 * Friendly illustration shown when there is nothing to list. The clipboard floats
 * gently and the sparkles twinkle.
 *
 * @author Asjid Siddique (30-C)
 */
public class EmptyStateView extends VBox {

    private final Label title = new Label();
    private final Label subtitle = new Label();
    private final Button action = new Button("Create your first task");

    /**
     * Creates the view.
     *
     * @param onCreate action for the call-to-action button
     */
    public EmptyStateView(Runnable onCreate) {
        setAlignment(Pos.CENTER);
        setSpacing(10);
        setMouseTransparent(false);
        setPickOnBounds(false);

        Group art = buildArt();
        title.getStyleClass().add("h2");
        subtitle.getStyleClass().add("muted");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(340);
        subtitle.setAlignment(Pos.CENTER);
        subtitle.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        action.getStyleClass().add("btn-primary");
        action.setOnAction(e -> onCreate.run());
        Animations.hoverScale(action, 1.06);
        VBox.setMargin(action, new javafx.geometry.Insets(14, 0, 0, 0));
        VBox.setMargin(title, new javafx.geometry.Insets(16, 0, 0, 0));

        getChildren().addAll(art, title, subtitle, action);
        setFiltered(false);
    }

    /**
     * Switches between the "no tasks yet" and the "nothing matches" message.
     *
     * @param filtered true when tasks exist but the filter or search hides them
     */
    public final void setFiltered(boolean filtered) {
        if (filtered) {
            title.setText("No matching tasks");
            subtitle.setText("Try another search word or choose a different filter.");
        } else {
            title.setText("No tasks yet");
            subtitle.setText("Create your first task and start getting things done.");
        }
        action.setVisible(!filtered);
        action.setManaged(!filtered);
    }

    private Group buildArt() {
        Rectangle board = new Rectangle(0, 0, 132, 164);
        board.setArcWidth(30);
        board.setArcHeight(30);
        board.getStyleClass().add("empty-board");
        board.setStrokeWidth(3);
        board.setStroke(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#7C6CFF")), new Stop(1, Color.web("#FF5CAA"))));

        Rectangle clip = new Rectangle(36, -12, 60, 26);
        clip.setArcWidth(14);
        clip.setArcHeight(14);
        clip.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#7C6CFF")), new Stop(1, Color.web("#C04DFF"))));

        Group art = new Group(board, clip);
        double[][] lines = {{26, 44, 80}, {26, 70, 58}, {26, 96, 70}};
        for (double[] l : lines) {
            Rectangle line = new Rectangle(l[0], l[1], l[2], 10);
            line.setArcWidth(10);
            line.setArcHeight(10);
            line.getStyleClass().add("empty-line");
            art.getChildren().add(line);
        }

        Circle badge = new Circle(112, 146, 26, Color.web("#2DD4A0"));
        Polyline check = new Polyline(101, 146, 109, 154, 124, 137);
        check.setStroke(Color.WHITE);
        check.setStrokeWidth(5);
        check.setStrokeLineCap(StrokeLineCap.ROUND);
        check.setStrokeLineJoin(StrokeLineJoin.ROUND);
        art.getChildren().addAll(badge, check);

        double[][] stars = {{-30, 30, 9}, {168, 24, 7}, {176, 110, 10}, {-24, 130, 6}};
        for (int i = 0; i < stars.length; i++) {
            Polygon star = star(stars[i][0], stars[i][1], stars[i][2]);
            art.getChildren().add(star);
            Timeline twinkle = new Timeline(
                    new KeyFrame(Duration.ZERO, new KeyValue(star.opacityProperty(), 0.25),
                            new KeyValue(star.scaleXProperty(), 0.7), new KeyValue(star.scaleYProperty(), 0.7)),
                    new KeyFrame(Duration.millis(900 + i * 220L), new KeyValue(star.opacityProperty(), 1, Interpolator.EASE_BOTH),
                            new KeyValue(star.scaleXProperty(), 1.15, Interpolator.EASE_BOTH),
                            new KeyValue(star.scaleYProperty(), 1.15, Interpolator.EASE_BOTH)));
            twinkle.setAutoReverse(true);
            twinkle.setCycleCount(Timeline.INDEFINITE);
            twinkle.setDelay(Duration.millis(i * 300L));
            twinkle.play();
        }

        Timeline bob = new Timeline(
                new KeyFrame(Duration.millis(2200),
                        new KeyValue(art.translateYProperty(), -10, Interpolator.EASE_BOTH),
                        new KeyValue(art.rotateProperty(), 2.5, Interpolator.EASE_BOTH)));
        art.setTranslateY(6);
        art.setRotate(-2.5);
        bob.setAutoReverse(true);
        bob.setCycleCount(Timeline.INDEFINITE);
        bob.play();
        return art;
    }

    private static Polygon star(double cx, double cy, double r) {
        Polygon p = new Polygon(cx, cy - r * 1.6, cx + r * 0.38, cy - r * 0.38, cx + r * 1.6, cy,
                cx + r * 0.38, cy + r * 0.38, cx, cy + r * 1.6, cx - r * 0.38, cy + r * 0.38,
                cx - r * 1.6, cy, cx - r * 0.38, cy - r * 0.38);
        p.setFill(Color.web("#B8A9FF"));
        return p;
    }
}
