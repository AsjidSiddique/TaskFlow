package com.taskmanager.gui.view.dialog;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableDoubleValue;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.nio.file.Path;

/**
 * Shows a screenshot of a task in a large size. The picture shrinks with the window.
 *
 * @author Asjid Siddique (30-C)
 */
public class ImagePreviewDialog extends VBox {

    /**
     * Creates the preview.
     *
     * @param file  the image file
     * @param hostW width of the area that holds the dialog
     * @param hostH height of the area that holds the dialog
     * @param close called when the user closes the preview
     */
    public ImagePreviewDialog(Path file, ObservableDoubleValue hostW, ObservableDoubleValue hostH, Runnable close) {
        getStyleClass().add("modal-card");
        setSpacing(14);
        setMaxHeight(USE_PREF_SIZE);

        Label title = new Label("Screenshot");
        title.getStyleClass().add("h2");
        Button closeBtn = new Button();
        closeBtn.setGraphic(Icons.vector(IconKind.CLOSE, 16, null));
        closeBtn.getStyleClass().add("icon-btn");
        closeBtn.setOnAction(e -> close.run());
        Animations.hoverScale(closeBtn, 1.12);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(title, spacer, closeBtn);
        header.setAlignment(Pos.CENTER_LEFT);

        ImageView view = new ImageView(new Image(file.toUri().toString(), true));
        view.setPreserveRatio(true);
        view.setSmooth(true);
        view.fitWidthProperty().bind(Bindings.max(200, Bindings.subtract(hostW, 140)));
        view.fitHeightProperty().bind(Bindings.max(140, Bindings.subtract(hostH, 210)));
        view.getStyleClass().add("preview-image");

        getChildren().addAll(header, view);
        setAlignment(Pos.TOP_CENTER);
    }
}
