package com.taskmanager.gui.view.dialog;

import com.taskmanager.gui.anim.Animations;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Layer that shows one dialog above the application. A dark backdrop fades in, the
 * content behind the dialog is blurred and the dialog pops in.
 *
 * @author Asjid Siddique (30-C)
 */
public class ModalHost extends StackPane {

    private final Region backdrop = new Region();
    private final StackPane holder = new StackPane();
    private final Node blurTarget;
    private final GaussianBlur blur = new GaussianBlur(0);
    private final javafx.scene.layout.VBox shell = new javafx.scene.layout.VBox();
    private Region current;
    private Runnable onBackdropClick;

    /**
     * Creates the host.
     *
     * @param blurTarget the node that is blurred while a dialog is open
     */
    public ModalHost(Node blurTarget) {
        this.blurTarget = blurTarget;
        backdrop.getStyleClass().add("modal-backdrop");
        backdrop.setOnMouseClicked(e -> {
            if (onBackdropClick != null) {
                onBackdropClick.run();
            }
        });
        holder.setAlignment(Pos.CENTER);
        holder.setPickOnBounds(false);
        shell.setAlignment(Pos.CENTER);
        shell.setFillWidth(false);
        shell.setPickOnBounds(false);
        getChildren().addAll(backdrop, holder);
        setVisible(false);
    }

    /**
     * Shows a dialog.
     *
     * @param dialog          the dialog card
     * @param onBackdropClick action when the user clicks outside the dialog, may be null
     * @param afterShown      action after the dialog is visible, for example to set focus
     */
    public void present(Region dialog, Runnable onBackdropClick, Runnable afterShown) {
        this.current = dialog;
        this.onBackdropClick = onBackdropClick;
        shell.maxWidthProperty().bind(widthProperty().subtract(32));
        shell.maxHeightProperty().bind(heightProperty().subtract(36));
        shell.getChildren().setAll(dialog);
        holder.getChildren().setAll(shell);
        setVisible(true);
        backdrop.setOpacity(0);
        blurTarget.setEffect(blur);
        ParallelTransition show = new ParallelTransition(
                new Timeline(new KeyFrame(Duration.millis(220),
                        new KeyValue(backdrop.opacityProperty(), 1, Animations.EASE_OUT),
                        new KeyValue(blur.radiusProperty(), 9, Animations.EASE_OUT))),
                Animations.popIn(dialog, 340));
        show.play();
        if (afterShown != null) {
            Platform.runLater(afterShown);
        }
    }

    /**
     * Closes the current dialog with an animation.
     *
     * @param after action after the dialog is gone, may be null
     */
    public void dismiss(Runnable after) {
        if (current == null) {
            return;
        }
        Region closing = current;
        current = null;
        onBackdropClick = null;
        Timeline out = new Timeline(new KeyFrame(Duration.millis(180),
                new KeyValue(backdrop.opacityProperty(), 0, Animations.EASE_OUT),
                new KeyValue(blur.radiusProperty(), 0, Animations.EASE_OUT),
                new KeyValue(closing.opacityProperty(), 0, Animations.EASE_OUT),
                new KeyValue(closing.scaleXProperty(), 0.94, Animations.EASE_OUT),
                new KeyValue(closing.scaleYProperty(), 0.94, Animations.EASE_OUT)));
        out.setOnFinished(e -> {
            shell.maxWidthProperty().unbind();
            shell.maxHeightProperty().unbind();
            shell.getChildren().clear();
            holder.getChildren().clear();
            setVisible(false);
            blurTarget.setEffect(null);
            if (after != null) {
                after.run();
            }
        });
        out.play();
    }

    /**
     * Tells whether a dialog is open.
     *
     * @return true when a dialog is shown
     */
    public boolean isShowing() {
        return current != null;
    }

    /** Runs the backdrop-click action, used by the Escape key. */
    public void requestClose() {
        if (onBackdropClick != null) {
            onBackdropClick.run();
        }
    }
}
