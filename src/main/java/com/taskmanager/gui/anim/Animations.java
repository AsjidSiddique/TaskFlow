package com.taskmanager.gui.anim;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.Node;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Region;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Reusable animations. All methods start the animation immediately and return the
 * {@link Timeline} so callers can chain or stop it.
 *
 * @author Asjid Siddique (30-C)
 */
public final class Animations {

    /** Fast start, soft stop. */
    public static final Interpolator EASE_OUT = Interpolator.SPLINE(0.22, 0.61, 0.36, 1.0);

    /** Soft start, soft stop. */
    public static final Interpolator EASE_IN_OUT = Interpolator.SPLINE(0.65, 0.0, 0.35, 1.0);

    /** Overshoots the target slightly and settles, gives a springy feel. */
    public static final Interpolator BACK_OUT = new Interpolator() {
        @Override
        protected double curve(double t) {
            double c1 = 1.70158;
            double c3 = c1 + 1;
            double x = t - 1;
            return 1 + c3 * x * x * x + c1 * x * x;
        }
    };

    private Animations() {
    }

    /**
     * Fades a node in from transparent.
     *
     * @param node    the node
     * @param ms      duration in milliseconds
     * @param delayMs delay before the animation starts
     * @return the running timeline
     */
    public static Timeline fadeIn(Node node, double ms, double delayMs) {
        node.setOpacity(0);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.opacityProperty(), 1, EASE_OUT)));
        t.setDelay(Duration.millis(delayMs));
        t.play();
        return t;
    }

    /**
     * Fades a node out and then runs an action.
     *
     * @param node       the node
     * @param ms         duration in milliseconds
     * @param onFinished action after the fade, may be null
     * @return the running timeline
     */
    public static Timeline fadeOut(Node node, double ms, Runnable onFinished) {
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.opacityProperty(), 0, EASE_OUT)));
        if (onFinished != null) {
            t.setOnFinished(e -> onFinished.run());
        }
        t.play();
        return t;
    }

    /**
     * Fades a node in while it moves vertically into its place.
     *
     * @param node    the node
     * @param dy      start offset in pixels, positive starts lower
     * @param ms      duration in milliseconds
     * @param delayMs delay before the animation starts
     * @return the running timeline
     */
    public static Timeline riseIn(Node node, double dy, double ms, double delayMs) {
        node.setOpacity(0);
        node.setTranslateY(dy);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.opacityProperty(), 1, EASE_OUT),
                new KeyValue(node.translateYProperty(), 0, EASE_OUT)));
        t.setDelay(Duration.millis(delayMs));
        t.play();
        return t;
    }

    /**
     * Fades a node in while it moves horizontally into its place.
     *
     * @param node    the node
     * @param dx      start offset in pixels, positive starts further right
     * @param ms      duration in milliseconds
     * @param delayMs delay before the animation starts
     * @return the running timeline
     */
    public static Timeline slideIn(Node node, double dx, double ms, double delayMs) {
        node.setOpacity(0);
        node.setTranslateX(dx);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.opacityProperty(), 1, EASE_OUT),
                new KeyValue(node.translateXProperty(), 0, EASE_OUT)));
        t.setDelay(Duration.millis(delayMs));
        t.play();
        return t;
    }

    /**
     * Pops a node in with a springy scale from 88 percent.
     *
     * @param node the node
     * @param ms   duration in milliseconds
     * @return the running timeline
     */
    public static Timeline popIn(Node node, double ms) {
        node.setOpacity(0);
        node.setScaleX(0.88);
        node.setScaleY(0.88);
        Timeline t = new Timeline(new KeyFrame(Duration.millis(ms),
                new KeyValue(node.opacityProperty(), 1, EASE_OUT),
                new KeyValue(node.scaleXProperty(), 1, BACK_OUT),
                new KeyValue(node.scaleYProperty(), 1, BACK_OUT)));
        t.play();
        return t;
    }

    /**
     * Shakes a node left and right, used for invalid input.
     *
     * @param node the node
     * @return the running timeline
     */
    public static Timeline shake(Node node) {
        double[] offsets = {0, -10, 9, -7, 5, -3, 0};
        Timeline t = new Timeline();
        for (int i = 0; i < offsets.length; i++) {
            t.getKeyFrames().add(new KeyFrame(Duration.millis(i * 60L),
                    new KeyValue(node.translateXProperty(), offsets[i])));
        }
        t.play();
        return t;
    }

    /**
     * Scales a node up briefly and back.
     *
     * @param node  the node
     * @param scale the peak scale, for example 1.1
     * @return the running timeline
     */
    public static Timeline pulse(Node node, double scale) {
        Timeline t = new Timeline(
                new KeyFrame(Duration.ZERO,
                        new KeyValue(node.scaleXProperty(), 1), new KeyValue(node.scaleYProperty(), 1)),
                new KeyFrame(Duration.millis(140),
                        new KeyValue(node.scaleXProperty(), scale, EASE_OUT),
                        new KeyValue(node.scaleYProperty(), scale, EASE_OUT)),
                new KeyFrame(Duration.millis(380),
                        new KeyValue(node.scaleXProperty(), 1, BACK_OUT),
                        new KeyValue(node.scaleYProperty(), 1, BACK_OUT)));
        t.play();
        return t;
    }

    /**
     * Scales a node while the mouse is over it.
     *
     * @param node  the node
     * @param scale the scale while hovered, for example 1.06
     */
    public static void hoverScale(Node node, double scale) {
        node.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> scaleTo(node, scale));
        node.addEventHandler(MouseEvent.MOUSE_EXITED, e -> scaleTo(node, 1));
    }

    private static void scaleTo(Node node, double scale) {
        new Timeline(new KeyFrame(Duration.millis(160),
                new KeyValue(node.scaleXProperty(), scale, EASE_OUT),
                new KeyValue(node.scaleYProperty(), scale, EASE_OUT))).play();
    }

    /**
     * Makes a region slide sideways, fade out and shrink to zero height, then runs an action.
     * The following siblings glide up while the height shrinks.
     *
     * @param region     the region to remove
     * @param ms         total duration in milliseconds
     * @param slideX     horizontal slide distance in pixels
     * @param onFinished action after the animation, may be null
     * @return the running timeline
     */
    public static Timeline collapse(Region region, double ms, double slideX, Runnable onFinished) {
        double h = region.getHeight();
        if (h <= 0) {
            if (onFinished != null) {
                onFinished.run();
            }
            return new Timeline();
        }
        Rectangle clip = new Rectangle(region.getWidth() + 80, h);
        clip.setTranslateX(-40);
        region.setClip(clip);
        region.setMinHeight(0);
        region.setPrefHeight(h);
        region.setMaxHeight(h);
        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(ms * 0.55),
                        new KeyValue(region.opacityProperty(), 0, EASE_OUT),
                        new KeyValue(region.translateXProperty(), slideX, EASE_OUT)),
                new KeyFrame(Duration.millis(ms),
                        new KeyValue(region.prefHeightProperty(), 0, EASE_IN_OUT),
                        new KeyValue(region.maxHeightProperty(), 0, EASE_IN_OUT),
                        new KeyValue(clip.heightProperty(), 0, EASE_IN_OUT)));
        t.setOnFinished(e -> {
            region.setClip(null);
            if (onFinished != null) {
                onFinished.run();
            }
        });
        t.play();
        return t;
    }

    /**
     * Grows a region from zero height to its natural height while fading it in.
     *
     * @param region   the region, already added to the scene graph
     * @param targetH  the final height in pixels
     * @param ms       duration in milliseconds
     * @return the running timeline
     */
    public static Timeline expand(Region region, double targetH, double ms) {
        Rectangle clip = new Rectangle(0, 0);
        clip.widthProperty().bind(region.widthProperty().add(80));
        clip.setTranslateX(-40);
        clip.setHeight(0);
        region.setClip(clip);
        region.setMinHeight(0);
        region.setPrefHeight(0);
        region.setMaxHeight(0);
        region.setOpacity(0);
        region.setTranslateY(-14);
        Timeline t = new Timeline(
                new KeyFrame(Duration.millis(ms),
                        new KeyValue(region.prefHeightProperty(), targetH, EASE_OUT),
                        new KeyValue(region.maxHeightProperty(), targetH, EASE_OUT),
                        new KeyValue(clip.heightProperty(), targetH, EASE_OUT),
                        new KeyValue(region.opacityProperty(), 1, EASE_OUT),
                        new KeyValue(region.translateYProperty(), 0, BACK_OUT)));
        t.setOnFinished(e -> {
            clip.widthProperty().unbind();
            region.setClip(null);
            region.setMinHeight(Region.USE_COMPUTED_SIZE);
            region.setPrefHeight(Region.USE_COMPUTED_SIZE);
            region.setMaxHeight(Region.USE_COMPUTED_SIZE);
        });
        t.play();
        return t;
    }
}
