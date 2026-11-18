package com.taskmanager.gui.view.dialog;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

/**
 * Dialog that asks the user to confirm deleting a task.
 *
 * @author Asjid Siddique (30-C)
 */
public class ConfirmDialog extends VBox {

    private final Button cancel = new Button("Cancel");

    /**
     * Creates the dialog.
     *
     * @param taskTitle title of the task that would be deleted
     * @param onConfirm action when the user confirms
     * @param onCancel  action when the user cancels
     */
    public ConfirmDialog(String taskTitle, Runnable onConfirm, Runnable onCancel) {
        getStyleClass().add("modal-card");
        setSpacing(18);
        setPrefWidth(420);
        setMaxWidth(420);
        setMaxHeight(USE_PREF_SIZE);
        setAlignment(Pos.CENTER_LEFT);

        Circle disc = new Circle(26, Color.web("#FF5C7A", 0.18));
        StackPane badge = new StackPane(disc, Icons.vector(IconKind.WARN, 26, Color.web("#FF5C7A")));

        Label title = new Label("Delete this task?");
        title.getStyleClass().add("h2");
        Label message = new Label("\u201C" + taskTitle + "\u201D will be removed permanently. This cannot be undone.");
        message.getStyleClass().add("muted");
        message.setWrapText(true);

        VBox texts = new VBox(6, title, message);
        HBox head = new HBox(16, badge, texts);
        head.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texts, Priority.ALWAYS);

        cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> onCancel.run());
        Button delete = new Button("Delete");
        delete.getStyleClass().add("btn-danger");
        delete.setOnAction(e -> onConfirm.run());
        Animations.hoverScale(delete, 1.05);
        Animations.hoverScale(cancel, 1.04);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox buttons = new HBox(12, spacer, cancel, delete);
        buttons.setPadding(new Insets(6, 0, 0, 0));

        getChildren().addAll(head, buttons);
    }

    /** Puts the keyboard focus on the safe button. */
    public void focusDefault() {
        cancel.requestFocus();
    }
}
