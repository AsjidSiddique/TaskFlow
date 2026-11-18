package com.taskmanager.gui.view.overlay;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.controller.TaskController.MessageType;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
import javafx.util.Duration;

/**
 * Shows short messages that slide in from the right and disappear by themselves.
 *
 * @author Asjid Siddique (30-C)
 */
public class ToastManager extends VBox {

    private static final int MAX_VISIBLE = 4;
    private static final double LIFETIME_MS = 3200;

    /** Creates the toast layer. It does not block clicks outside the toasts. */
    public ToastManager() {
        setAlignment(Pos.TOP_RIGHT);
        setPadding(new Insets(24, 28, 0, 0));
        setPickOnBounds(false);
        setSpacing(0);
        setMaxHeight(USE_PREF_SIZE);
        setMaxWidth(USE_PREF_SIZE);
        StackPane.setAlignment(this, Pos.TOP_RIGHT);
    }

    /**
     * Shows a message.
     *
     * @param type kind of message, selects colour and icon
     * @param text the message text
     */
    public void show(MessageType type, String text) {
        while (getChildren().size() >= MAX_VISIBLE) {
            getChildren().remove(0);
        }
        Color color = switch (type) {
            case SUCCESS -> Color.web("#2DD4A0");
            case ERROR -> Color.web("#FF5C7A");
            case INFO -> Color.web("#4F8CFF");
        };
        IconKind icon = switch (type) {
            case SUCCESS -> IconKind.CHECK;
            case ERROR -> IconKind.WARN;
            case INFO -> IconKind.INFO;
        };

        StackPane badge = new StackPane(new Circle(15, color.deriveColor(0, 1, 1, 0.20)),
                Icons.vector(icon, 16, color));
        Label label = new Label(text);
        label.getStyleClass().add("toast-text");
        label.setWrapText(true);
        label.setMaxWidth(300);
        HBox content = new HBox(12, badge, label);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(14, 18, 16, 14));

        Rectangle bar = new Rectangle(0, 3, color);
        bar.widthProperty().bind(content.widthProperty());
        Scale scale = new Scale(1, 1, 0, 0);
        bar.getTransforms().add(scale);
        StackPane.setAlignment(bar, Pos.BOTTOM_LEFT);

        StackPane toast = new StackPane(content, bar);
        toast.getStyleClass().add("toast");
        toast.setMinWidth(260);
        toast.setMaxWidth(380);
        VBox.setMargin(toast, new Insets(0, 0, 12, 0));
        getChildren().add(toast);

        Animations.slideIn(toast, 70, 380, 0);
        new Timeline(new KeyFrame(Duration.millis(LIFETIME_MS),
                new KeyValue(scale.xProperty(), 0))).play();

        PauseTransition wait = new PauseTransition(Duration.millis(LIFETIME_MS));
        wait.setOnFinished(e -> {
            if (toast.getParent() != null) {
                Animations.collapse(toast, 320, 60, () -> getChildren().remove(toast));
            }
        });
        wait.play();
    }
}
