package com.taskmanager.gui.view.component;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import com.taskmanager.gui.util.RichText;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;

/**
 * Formatting bar for a note: Bold, Italic, Underline, Strikethrough, Bullets and Screenshot,
 * like the toolbar of the Windows Sticky Notes.
 *
 * @author Asjid Siddique (30-C)
 */
public class RichToolbar extends HBox {

    private final Button screenshot = new Button("Screenshot");

    /**
     * Creates the toolbar.
     *
     * @param target       the text area that is formatted
     * @param onScreenshot called when the Screenshot button is pressed
     */
    public RichToolbar(TextArea target, Runnable onScreenshot) {
        getStyleClass().add("rt-toolbar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(2);
        setPadding(new Insets(6, 8, 6, 8));

        getChildren().addAll(
                formatButton("B", Font.font("System", FontWeight.BOLD, 15), false, false,
                        "Bold  (Ctrl+B)", () -> RichText.toggleMarker(target, RichText.BOLD)),
                formatButton("I", Font.font("System", FontPosture.ITALIC, 15), false, false,
                        "Italic  (Ctrl+I)", () -> RichText.toggleMarker(target, RichText.ITALIC)),
                formatButton("U", Font.font("System", 15), true, false,
                        "Underline  (Ctrl+U)", () -> RichText.toggleMarker(target, RichText.UNDERLINE)),
                formatButton("S", Font.font("System", 15), false, true,
                        "Strikethrough  (Ctrl+Shift+X)", () -> RichText.toggleMarker(target, RichText.STRIKE)),
                formatButton("\u2630", Font.font("System", 14), false, false,
                        "Bullet list", () -> RichText.toggleBullets(target)));

        Separator separator = new Separator(javafx.geometry.Orientation.VERTICAL);
        separator.setPadding(new Insets(0, 6, 0, 6));

        screenshot.setGraphic(Icons.vector(IconKind.CAMERA, 16, null));
        screenshot.setGraphicTextGap(8);
        screenshot.getStyleClass().add("rt-screenshot");
        screenshot.setFocusTraversable(false);
        screenshot.setTooltip(new Tooltip("Capture part of the screen and attach it  (Ctrl+Shift+S)"));
        screenshot.setOnAction(e -> onScreenshot.run());
        Animations.hoverScale(screenshot, 1.04);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label hint = new Label("Ctrl+B / I / U");
        hint.getStyleClass().add("faint");
        hint.setStyle("-fx-font-size: 11px;");
        getChildren().addAll(separator, screenshot, spacer, hint);
    }

    private static Button formatButton(String text, Font font, boolean underline, boolean strike,
                                       String tip, Runnable action) {
        Button b = new Button(text);
        b.setFont(font);
        b.getStyleClass().add("rt-btn");
        b.setFocusTraversable(false);
        b.setTooltip(new Tooltip(tip));
        if (underline) {
            b.setStyle("-fx-underline: true;");
        }
        if (strike) {
            b.setStyle("-fx-strikethrough: true;");
        }
        b.setOnAction(e -> action.run());
        return b;
    }

    /**
     * Enables or disables the Screenshot button, for example while a capture is running.
     *
     * @param busy true while a screenshot is being taken
     */
    public void setBusy(boolean busy) {
        screenshot.setDisable(busy);
    }
}
