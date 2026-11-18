package com.taskmanager.gui.util;

import javafx.animation.PauseTransition;
import javafx.embed.swing.SwingFXUtils;
import javafx.geometry.Rectangle2D;
import javafx.scene.image.Image;
import javafx.scene.image.WritableImage;
import javafx.scene.robot.Robot;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.function.Consumer;
import javax.imageio.ImageIO;

/**
 * Takes a screenshot like the Windows snipping tool: the program window hides for a moment, the
 * screen is captured, and the user drags a rectangle to choose the part to keep.
 *
 * @author Asjid Siddique (30-C)
 */
public final class ScreenshotService {

    private ScreenshotService() {
    }

    /**
     * Starts a screenshot. The result is delivered on the JavaFX thread.
     *
     * @param owner   the program window, hidden while the screen is captured
     * @param onPng   receives the PNG bytes of the chosen area (not called when the user cancels)
     * @param onError receives a readable error message
     * @param onCancel called when the user closes the selection without choosing an area
     */
    public static void capture(Stage owner, Consumer<byte[]> onPng, Consumer<String> onError, Runnable onCancel) {
        double previousOpacity = owner.getOpacity();
        Rectangle2D area = screenOf(owner).getBounds();
        owner.setOpacity(0);
        PauseTransition wait = new PauseTransition(Duration.millis(380));
        wait.setOnFinished(e -> {
            WritableImage shot;
            try {
                shot = new Robot().getScreenCapture(null, area.getMinX(), area.getMinY(),
                        area.getWidth(), area.getHeight(), false);
            } catch (RuntimeException ex) {
                owner.setOpacity(previousOpacity);
                onError.accept("The screen could not be captured on this system.");
                return;
            }
            owner.setOpacity(previousOpacity);
            SnipOverlay.show(shot, area, cropped -> {
                try {
                    onPng.accept(toPng(cropped));
                } catch (IOException ex) {
                    onError.accept("The screenshot could not be converted: " + ex.getMessage());
                }
            }, onCancel);
            owner.toFront();
        });
        wait.play();
    }

    /**
     * Encodes an image as PNG.
     *
     * @param image the image
     * @return the PNG file content
     * @throws IOException when encoding fails
     */
    public static byte[] toPng(Image image) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        if (!ImageIO.write(SwingFXUtils.fromFXImage(image, null), "png", out)) {
            throw new IOException("no PNG encoder available");
        }
        return out.toByteArray();
    }

    private static Screen screenOf(Stage owner) {
        var screens = Screen.getScreensForRectangle(owner.getX() + owner.getWidth() / 2,
                owner.getY() + owner.getHeight() / 2, 1, 1);
        return screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
    }
}
