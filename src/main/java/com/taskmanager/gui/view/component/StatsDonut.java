package com.taskmanager.gui.view.component;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.StatusStyle;
import com.taskmanager.model.TaskModels.TaskStatistics;
import com.taskmanager.model.TaskModels.TaskStatus;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.StrokeLineCap;
import javafx.util.Duration;

/**
 * Ring chart that shows the share of pending, in progress and completed tasks.
 * The arcs grow smoothly and the percentage counts up whenever the statistics change.
 *
 * @author Asjid Siddique (30-C)
 */
public class StatsDonut extends StackPane {

    private static final double SIZE = 148;
    private static final double RADIUS = 58;
    private static final double WIDTH = 15;

    private final Arc pending = ring(StatusStyle.color(TaskStatus.PENDING));
    private final Arc progress = ring(StatusStyle.color(TaskStatus.IN_PROGRESS));
    private final Arc done = ring(StatusStyle.color(TaskStatus.COMPLETED));
    private final Label percent = new Label("0%");
    private final DoubleProperty shown = new SimpleDoubleProperty(0);
    private Timeline running;

    /** Creates an empty ring. */
    public StatsDonut() {
        Arc track = new Arc(SIZE / 2, SIZE / 2, RADIUS, RADIUS, 0, 360);
        track.setType(ArcType.OPEN);
        track.setStrokeWidth(WIDTH);
        track.setFill(Color.TRANSPARENT);
        track.getStyleClass().add("donut-track");

        Pane canvas = new Pane(track, pending, progress, done);
        canvas.setPrefSize(SIZE, SIZE);
        canvas.setMinSize(SIZE, SIZE);
        canvas.setMaxSize(SIZE, SIZE);

        percent.getStyleClass().add("donut-percent");
        Label caption = new Label("completed");
        caption.getStyleClass().addAll("muted", "donut-caption");
        VBox center = new VBox(0, percent, caption);
        center.setAlignment(Pos.CENTER);
        center.setMouseTransparent(true);

        shown.addListener((o, a, b) -> percent.setText(Math.round(b.doubleValue() * 100) + "%"));
        getChildren().addAll(canvas, center);
        setMaxSize(SIZE, SIZE);
    }

    private static Arc ring(Color color) {
        Arc arc = new Arc(SIZE / 2, SIZE / 2, RADIUS, RADIUS, 90, 0);
        arc.setType(ArcType.OPEN);
        arc.setStroke(color);
        arc.setStrokeWidth(WIDTH);
        arc.setStrokeLineCap(StrokeLineCap.BUTT);
        arc.setFill(Color.TRANSPARENT);
        return arc;
    }

    /**
     * Animates the ring to new values.
     *
     * @param stats the statistics to show
     */
    public void setStatistics(TaskStatistics stats) {
        double total = Math.max(1, stats.total());
        double lenPending = -stats.pending() / total * 360;
        double lenProgress = -stats.inProgress() / total * 360;
        double lenDone = -stats.completed() / total * 360;
        double startPending = 90;
        double startProgress = startPending + lenPending;
        double startDone = startProgress + lenProgress;

        if (running != null) {
            running.stop();
        }
        running = new Timeline(new KeyFrame(Duration.millis(750),
                new KeyValue(pending.startAngleProperty(), startPending, Animations.EASE_OUT),
                new KeyValue(pending.lengthProperty(), lenPending, Animations.EASE_OUT),
                new KeyValue(progress.startAngleProperty(), startProgress, Animations.EASE_OUT),
                new KeyValue(progress.lengthProperty(), lenProgress, Animations.EASE_OUT),
                new KeyValue(done.startAngleProperty(), startDone, Animations.EASE_OUT),
                new KeyValue(done.lengthProperty(), lenDone, Animations.EASE_OUT),
                new KeyValue(shown, stats.completionRate(), Animations.EASE_OUT)));
        running.play();
    }
}
