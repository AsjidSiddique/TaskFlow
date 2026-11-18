package com.taskmanager.gui.util;

import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.util.function.Consumer;

/**
 * Full-screen window that shows the captured screen dimmed and lets the user drag the area to keep.
 *
 * @author Asjid Siddique (30-C)
 */
final class SnipOverlay {

    private SnipOverlay() {
    }

    static void show(WritableImage screen, Rectangle2D bounds, Consumer<WritableImage> onChosen, Runnable onCancel) {
        double w = bounds.getWidth();
        double h = bounds.getHeight();
        double scaleX = screen.getWidth() / w;
        double scaleY = screen.getHeight() / h;

        ImageView picture = new ImageView(screen);
        picture.setFitWidth(w);
        picture.setFitHeight(h);

        Rectangle full = new Rectangle(w, h);
        Rectangle hole = new Rectangle();
        Shape dim = Shape.subtract(full, hole);
        dim.setFill(Color.rgb(8, 8, 24, 0.55));
        dim.setMouseTransparent(true);

        Rectangle frame = new Rectangle();
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web("#B9B0FF"));
        frame.setStrokeWidth(2);
        frame.getStrokeDashArray().addAll(8.0, 5.0);
        frame.setMouseTransparent(true);
        frame.setVisible(false);

        Label hint = new Label("Drag to choose an area   \u00B7   Enter = whole screen   \u00B7   Esc = cancel");
        hint.setStyle("-fx-background-color: rgba(25,26,56,0.92); -fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-font-weight: bold; -fx-padding: 10 18 10 18; -fx-background-radius: 18;");
        hint.setMouseTransparent(true);

        Pane layer = new Pane(picture, dim, frame);
        StackPane root = new StackPane(layer, hint);
        StackPane.setAlignment(hint, Pos.TOP_CENTER);
        StackPane.setMargin(hint, new javafx.geometry.Insets(26, 0, 0, 0));
        root.setCursor(Cursor.CROSSHAIR);

        Stage stage = new Stage(StageStyle.UNDECORATED);
        stage.setAlwaysOnTop(true);
        stage.setX(bounds.getMinX());
        stage.setY(bounds.getMinY());
        stage.setWidth(w);
        stage.setHeight(h);
        Scene scene = new Scene(root, w, h, Color.BLACK);
        stage.setScene(scene);

        double[] origin = new double[2];
        boolean[] dragging = {false};

        boolean[] chosen = {false};
        stage.setOnHidden(e -> {
            if (!chosen[0]) {
                onCancel.run();
            }
        });
        Consumer<Rectangle2D> choose = r -> {
            chosen[0] = true;
            stage.close();
            int x = (int) Math.max(0, Math.round(r.getMinX() * scaleX));
            int y = (int) Math.max(0, Math.round(r.getMinY() * scaleY));
            int cw = (int) Math.min(screen.getWidth() - x, Math.round(r.getWidth() * scaleX));
            int ch = (int) Math.min(screen.getHeight() - y, Math.round(r.getHeight() * scaleY));
            PixelReader reader = screen.getPixelReader();
            onChosen.accept(new WritableImage(reader, x, y, Math.max(1, cw), Math.max(1, ch)));
        };

        root.setOnMousePressed(e -> {
            origin[0] = e.getX();
            origin[1] = e.getY();
            dragging[0] = true;
            frame.setVisible(true);
            update(frame, hole, layer, full, origin[0], origin[1], e.getX(), e.getY());
        });
        root.setOnMouseDragged(e -> {
            if (dragging[0]) {
                update(frame, hole, layer, full, origin[0], origin[1],
                        Math.max(0, Math.min(w, e.getX())), Math.max(0, Math.min(h, e.getY())));
            }
        });
        root.setOnMouseReleased(e -> {
            if (!dragging[0]) {
                return;
            }
            dragging[0] = false;
            if (frame.getWidth() > 8 && frame.getHeight() > 8) {
                choose.accept(new Rectangle2D(frame.getX(), frame.getY(), frame.getWidth(), frame.getHeight()));
            } else {
                frame.setVisible(false);
                hole.setWidth(0);
                hole.setHeight(0);
            }
        });
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                stage.close();
            } else if (e.getCode() == KeyCode.ENTER) {
                choose.accept(new Rectangle2D(0, 0, w, h));
            }
        });
        stage.show();
        stage.requestFocus();
        root.requestFocus();
    }

    private static void update(Rectangle frame, Rectangle hole, Pane layer, Rectangle full,
                               double x1, double y1, double x2, double y2) {
        double x = Math.min(x1, x2);
        double y = Math.min(y1, y2);
        double rw = Math.abs(x2 - x1);
        double rh = Math.abs(y2 - y1);
        frame.setX(x);
        frame.setY(y);
        frame.setWidth(rw);
        frame.setHeight(rh);
        hole.setX(x);
        hole.setY(y);
        hole.setWidth(rw);
        hole.setHeight(rh);
        Shape fresh = Shape.subtract(full, hole);
        fresh.setFill(Color.rgb(8, 8, 24, 0.55));
        fresh.setMouseTransparent(true);
        layer.getChildren().set(1, fresh);
    }
}
