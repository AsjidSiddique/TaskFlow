package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.AnimatedBackground;
import com.taskmanager.gui.controller.TaskController.MessageType;
import com.taskmanager.gui.controller.TaskController;
import com.taskmanager.gui.controller.TaskController.TaskFilter;
import com.taskmanager.gui.controller.TaskController.TaskView;
import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.Theme;
import com.taskmanager.gui.view.dialog.ConfirmDialog;
import com.taskmanager.gui.view.dialog.ImagePreviewDialog;
import com.taskmanager.gui.view.dialog.ModalHost;
import com.taskmanager.gui.view.dialog.TaskFormDialog;
import com.taskmanager.gui.view.overlay.SplashOverlay;
import com.taskmanager.gui.view.overlay.ToastManager;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskQuery;
import com.taskmanager.model.TaskModels.TaskStatistics;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.service.TaskService.TaskChangeEvent;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Root of the user interface. Builds all parts, forwards their requests to the
 * {@link TaskController} and implements {@link TaskView} so the controller can update it.
 *
 * @author Asjid Siddique (30-C)
 */
public class MainView extends StackPane implements TaskView, TaskCardActions {

    private final TaskController controller;
    private final Consumer<Theme> onThemeChanged;
    private final AnimatedBackground background = new AnimatedBackground();
    private final BorderPane content = new BorderPane();
    private final SidebarView sidebar;
    private final HeaderView header;
    private final FilterBar filterBar;
    private final TaskListPane listPane;
    private final ModalHost modalHost;
    private final ToastManager toasts = new ToastManager();
    private Theme theme;
    private TaskStatistics lastStats = TaskStatistics.empty();
    private int visibleCount;
    private Map<String, Integer> categoryCounts = Map.of();

    /**
     * Builds the user interface.
     *
     * @param controller     the presenter
     * @param initialTheme   the theme to start with
     * @param onThemeChanged called after the user changed the theme, for saving the choice
     */
    public MainView(TaskController controller, Theme initialTheme, Consumer<Theme> onThemeChanged) {
        this.controller = controller;
        this.theme = initialTheme;
        this.onThemeChanged = onThemeChanged;
        getStyleClass().add("root-stack");
        setFocusTraversable(true);

        sidebar = new SidebarView(initialTheme, controller::setFilter, controller::setCategory, this::toggleTheme);
        filterBar = new FilterBar(controller);
        header = new HeaderView(controller::setSearchText, this::openNewTaskForm, filterBar);
        listPane = new TaskListPane(this, this::openNewTaskForm);

        content.setLeft(sidebar);
        content.setCenter(new VBox(header, listPane));
        VBox.setVgrow(listPane, javafx.scene.layout.Priority.ALWAYS);

        modalHost = new ModalHost(content);
        getChildren().addAll(background, content, modalHost, toasts);
        applyTheme(initialTheme);
        widthProperty().addListener((o, was, now) -> applyLayout(now.doubleValue()));

        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.N && e.isControlDown()) {
                openNewTaskForm();
                e.consume();
            } else if (e.getCode() == KeyCode.F && e.isControlDown()) {
                header.focusSearch();
                e.consume();
            } else if (e.getCode() == KeyCode.ESCAPE && modalHost.isShowing()) {
                modalHost.requestClose();
                e.consume();
            }
        });
    }

    /**
     * Plays the start animation: splash screen, then sidebar and header slide in.
     *
     * @param onReady action after the splash has gone, used to load the data
     */
    /**
     * Adapts the layout to the window width: full sidebar, narrow icon rail, or a stacked header.
     *
     * @param width the current width in pixels
     */
    private void applyLayout(double width) {
        if (width <= 0) {
            return;
        }
        boolean rail = width < 1000;
        boolean narrow = width < 760;
        sidebar.setCompact(rail);
        header.setStacked(narrow);
        listPane.setCompact(narrow);
    }

    public void playIntro(Runnable onReady) {
        content.setOpacity(0);
        SplashOverlay splash = new SplashOverlay(() -> {
            getChildren().removeIf(n -> n instanceof SplashOverlay);
            content.setOpacity(1);
            sidebar.playIntro();
            requestFocus();
            Animations.riseIn(header, -24, 560, 80);
            onReady.run();
        });
        getChildren().add(splash);
    }

    private void applyTheme(Theme newTheme) {
        getStyleClass().removeAll(Theme.DARK.getStyleClass(), Theme.LIGHT.getStyleClass());
        getStyleClass().add(newTheme.getStyleClass());
        background.applyTheme(newTheme == Theme.DARK);
    }

    private void toggleTheme() {
        WritableImage snapshot = snapshot(null, null);
        ImageView cover = new ImageView(snapshot);
        cover.setFitWidth(getWidth());
        cover.setFitHeight(getHeight());
        cover.setMouseTransparent(true);
        getChildren().add(cover);
        theme = theme.toggled();
        applyTheme(theme);
        onThemeChanged.accept(theme);
        Timeline fade = new Timeline(new KeyFrame(Duration.millis(520),
                new KeyValue(cover.opacityProperty(), 0, Animations.EASE_OUT)));
        fade.setOnFinished(e -> getChildren().remove(cover));
        fade.play();
    }

    private void openNewTaskForm() {
        openForm(null);
    }

    private void openForm(Task editing) {
        if (modalHost.isShowing()) {
            return;
        }
        TaskFormDialog dialog = new TaskFormDialog(controller, editing, () -> modalHost.dismiss(null));
        modalHost.present(dialog, dialog::cancel, dialog::focusFirst);
    }

    @Override
    public void onEdit(Task task) {
        openForm(task);
    }

    @Override
    public void onDelete(Task task) {
        if (modalHost.isShowing()) {
            return;
        }
        ConfirmDialog dialog = new ConfirmDialog(task.getTitle(),
                () -> modalHost.dismiss(() -> controller.deleteTask(task.getId())),
                () -> modalHost.dismiss(null));
        modalHost.present(dialog, () -> modalHost.dismiss(null), dialog::focusDefault);
    }

    @Override
    public void onPreview(Task task, String attachment) {
        if (modalHost.isShowing()) {
            return;
        }
        ImagePreviewDialog dialog = new ImagePreviewDialog(controller.attachmentPath(attachment),
                modalHost.widthProperty(), modalHost.heightProperty(), () -> modalHost.dismiss(null));
        modalHost.present(dialog, () -> modalHost.dismiss(null), null);
    }

    @Override
    public java.nio.file.Path attachmentFile(String attachment) {
        return controller.attachmentPath(attachment);
    }

    @Override
    public void onStatusSelected(Task task, TaskStatus status) {
        controller.changeStatus(task.getId(), status);
    }

    @Override
    public void onTasksChanged(List<Task> visibleTasks, TaskChangeEvent cause, int totalTasks) {
        visibleCount = visibleTasks.size();
        listPane.showTasks(visibleTasks, cause, totalTasks);
        updateSubtitle();
    }

    @Override
    public void onStatisticsChanged(TaskStatistics statistics) {
        lastStats = statistics;
        sidebar.setStatistics(statistics);
        updateSubtitle();
    }

    @Override
    public void onFilterChanged(TaskFilter filter) {
        sidebar.select(filter, true);
        filterBar.setStatus(filter);
        updateTitle();
    }

    @Override
    public void onQueryChanged(TaskQuery query) {
        filterBar.setQuery(query);
        sidebar.setCategories(categoryCounts, query.category());
        sidebar.select(TaskFilter.fromStatus(query.status()), true);
        updateTitle();
    }

    @Override
    public void onCategoriesChanged(List<String> names, Map<String, Integer> counts) {
        categoryCounts = counts;
        filterBar.setCategories(names);
        sidebar.setCategories(counts, controller.getQuery().category());
    }

    private void updateTitle() {
        TaskQuery q = controller.getQuery();
        String base = TaskFilter.fromStatus(q.status()).getLabel();
        header.setTitle(q.category() == null ? base : base + "  \u00B7  " + q.category());
    }

    @Override
    public void onMessage(MessageType type, String text) {
        toasts.show(type, text);
    }

    private void updateSubtitle() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.ENGLISH));
        String count = visibleCount == 1 ? "1 task" : visibleCount + " tasks";
        header.setSubtitle(date + "   \u00B7   " + count);
    }
}
