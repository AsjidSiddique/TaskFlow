package com.taskmanager.gui;

import com.taskmanager.gui.controller.TaskController;
import com.taskmanager.gui.util.Theme;
import com.taskmanager.gui.view.MainView;
import com.taskmanager.repository.TaskFile.AttachmentStore;
import com.taskmanager.repository.TaskFile;
import com.taskmanager.service.TaskService;
import javafx.application.Application;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.InputStream;
import java.util.prefs.Preferences;

/**
 * JavaFX application. Acts as the composition root: it creates the storage, service,
 * controller and view and connects them. No other class creates these objects.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskManagerApp extends Application {

    private static final String THEME_KEY = "theme";
    private static final int[] ICON_SIZES = {16, 32, 48, 64, 128, 256};

    /** Creates the application object; JavaFX calls this, not the program. */
    public TaskManagerApp() {
    }

    @Override
    public void start(Stage stage) {
        java.nio.file.Path dataFile = TaskFile.defaultPath();
        TaskService service = new TaskService(new TaskFile(dataFile));
        TaskController controller = new TaskController(service, AttachmentStore.besides(dataFile));

        Preferences prefs = Preferences.userNodeForPackage(TaskManagerApp.class);
        Theme theme = Theme.fromName(prefs.get(THEME_KEY, Theme.DARK.name()));

        MainView view = new MainView(controller, theme, chosen -> prefs.put(THEME_KEY, chosen.name()));
        controller.attach(view);

        // "restored" size: a comfortable window that always fits the screen and is centred
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double width = Math.min(1240, screen.getWidth() * 0.86);
        double height = Math.min(800, screen.getHeight() * 0.86);
        stage.setWidth(width);
        stage.setHeight(height);
        stage.setX(screen.getMinX() + (screen.getWidth() - width) / 2);
        stage.setY(screen.getMinY() + (screen.getHeight() - height) / 2);

        Scene scene = new Scene(view, width, height);
        scene.setFill(Color.web("#0b0c1c"));
        scene.getStylesheets().add(getClass().getResource("/css/taskflow.css").toExternalForm());

        stage.setTitle("TaskFlow - Task Management System - ( Asjid Siddique 30-C )");
        stage.setMinWidth(Math.min(520, screen.getWidth()));
        stage.setMinHeight(Math.min(480, screen.getHeight()));
        loadIcons(stage);
        stage.setScene(scene);
        stage.setMaximized(true);
        stage.show();

        view.playIntro(controller::start);
    }

    private void loadIcons(Stage stage) {
        for (int size : ICON_SIZES) {
            try (InputStream in = getClass().getResourceAsStream("/icons/app-" + size + ".png")) {
                if (in != null) {
                    stage.getIcons().add(new Image(in));
                }
            } catch (java.io.IOException ignored) {
                // a missing window icon is not worth stopping the program
            }
        }
    }
}
