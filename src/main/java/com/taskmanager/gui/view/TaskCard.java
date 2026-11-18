package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.util.CategoryStyle;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import com.taskmanager.gui.util.RichText;
import com.taskmanager.gui.util.StatusStyle;
import com.taskmanager.gui.view.component.SegmentedStatusControl;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskStatus;
import javafx.animation.FillTransition;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Visual card of one task: status button, title, description, dates, status switch and
 * edit/delete buttons. The card lifts when hovered and animates when its task changes.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskCard extends StackPane {

    private static final DateTimeFormatter SAME_YEAR = DateTimeFormatter.ofPattern("MMM d, HH:mm", Locale.ENGLISH);
    private static final DateTimeFormatter OTHER_YEAR = DateTimeFormatter.ofPattern("MMM d yyyy, HH:mm", Locale.ENGLISH);

    private final TaskCardActions actions;
    private Task task;

    private final HBox body = new HBox(16);
    private final Rectangle accent = new Rectangle(5, 40);
    private final Circle disc = new Circle(21);
    private final StackPane statusButton = new StackPane();
    private final Label titleLabel = new Label();
    private final VBox descriptionBox = new VBox();
    private final FlowPane chips = new FlowPane(8, 6);
    private final FlowPane thumbs = new FlowPane(8, 8);
    private final Label metaLabel = new Label();
    private final SegmentedStatusControl statusControl;
    private final DropShadow shadow = new DropShadow(18, 0, 6, Color.rgb(0, 0, 0, 0.25));

    /**
     * Creates a card.
     *
     * @param task    the task to show
     * @param actions receives the user's requests
     */
    public TaskCard(Task task, TaskCardActions actions) {
        this.task = task;
        this.actions = actions;
        setPadding(new Insets(0, 0, 14, 0));

        statusControl = new SegmentedStatusControl(task.getStatus(), 84, 28);
        statusControl.setOnUserSelect(s -> actions.onStatusSelected(this.task, s));

        body.getStyleClass().add("task-card");
        body.setPadding(new Insets(18, 20, 18, 18));
        body.setAlignment(Pos.TOP_LEFT);
        body.setEffect(shadow);

        accent.setArcWidth(5);
        accent.setArcHeight(5);
        accent.setManaged(false);
        accent.setLayoutX(18);
        accent.setLayoutY(18);
        accent.heightProperty().bind(Bindings.max(12, body.heightProperty().subtract(36)));
        Region accentSlot = new Region();
        accentSlot.setMinWidth(5);
        accentSlot.setPrefWidth(5);
        accentSlot.setMaxWidth(5);

        disc.setStrokeWidth(2);
        statusButton.getChildren().add(disc);
        statusButton.setMaxSize(42, 42);
        statusButton.setMinSize(42, 42);
        statusButton.setCursor(Cursor.HAND);
        statusButton.setOnMouseClicked(e -> actions.onStatusSelected(this.task, this.task.getStatus().next()));
        Animations.hoverScale(statusButton, 1.1);
        Tooltip.install(statusButton, new Tooltip("Click to move to the next status"));

        titleLabel.getStyleClass().add("task-title");
        titleLabel.setWrapText(true);
        titleLabel.setMaxWidth(Double.MAX_VALUE);
        descriptionBox.setMaxWidth(Double.MAX_VALUE);
        metaLabel.getStyleClass().addAll("task-meta", "faint");

        HBox footer = new HBox(10, Icons.create(IconKind.CLOCK, 14, null), metaLabel);
        footer.setAlignment(Pos.CENTER_LEFT);
        Region footerSpacer = new Region();
        HBox.setHgrow(footerSpacer, Priority.ALWAYS);
        FlowPane footerRow = new FlowPane(16, 8, footer, statusControl);
        footerRow.setAlignment(Pos.CENTER_LEFT);
        footerRow.setRowValignment(javafx.geometry.VPos.CENTER);

        VBox center = new VBox(6, titleLabel, descriptionBox, chips, thumbs, footerRow);
        center.setFillWidth(true);
        VBox.setMargin(footerRow, new Insets(8, 0, 0, 0));
        HBox.setHgrow(center, Priority.ALWAYS);

        Button edit = iconButton(IconKind.EDIT, "Edit task", false);
        edit.setOnAction(e -> actions.onEdit(this.task));
        Button delete = iconButton(IconKind.DELETE, "Delete task", true);
        delete.setOnAction(e -> actions.onDelete(this.task));
        HBox buttons = new HBox(4, edit, delete);
        buttons.setAlignment(Pos.TOP_RIGHT);

        body.getChildren().addAll(accent, accentSlot, statusButton, center, buttons);
        getChildren().add(body);

        body.setOnMouseEntered(e -> hover(true));
        body.setOnMouseExited(e -> hover(false));

        bindTexts();
        applyStatusLook(task.getStatus(), false);
        statusControl.setStatus(task.getStatus(), false);
    }

    private static Button iconButton(IconKind kind, String tip, boolean danger) {
        Button button = new Button();
        button.setGraphic(Icons.create(kind, 18, null));
        button.getStyleClass().add("icon-btn");
        if (danger) {
            button.getStyleClass().add("icon-btn-danger");
        }
        button.setFocusTraversable(false);
        button.setTooltip(new Tooltip(tip));
        Animations.hoverScale(button, 1.12);
        return button;
    }

    /**
     * Returns the id of the task shown.
     *
     * @return the task id
     */
    public long getTaskId() {
        return task.getId();
    }

    /**
     * Shows changed task data with animations.
     *
     * @param updated the new task data
     * @param flash   true to pulse the card, used for the task that was just changed
     */
    public void update(Task updated, boolean flash) {
        TaskStatus old = task.getStatus();
        this.task = updated;
        bindTexts();
        if (old != updated.getStatus()) {
            applyStatusLook(updated.getStatus(), true);
            statusControl.setStatus(updated.getStatus(), true);
            Animations.pulse(statusButton, 1.25);
        }
        if (flash) {
            Animations.pulse(body, 1.018);
        }
    }

    private void bindTexts() {
        titleLabel.setText(task.getTitle());
        boolean hasText = !task.getDescription().isBlank();
        descriptionBox.getChildren().clear();
        if (hasText) {
            descriptionBox.getChildren().add(RichText.render(task.getDescription(), "rich-text-card", 14));
        }
        descriptionBox.setVisible(hasText);
        descriptionBox.setManaged(hasText);
        metaLabel.setText("Created " + format(task.getCreatedAt())
                + (task.isEdited() ? "   \u00B7   edited " + format(task.getUpdatedAt()) : ""));
        buildChips();
        buildThumbnails();
    }

    private void buildChips() {
        chips.getChildren().clear();
        Color categoryColor = CategoryStyle.color(task.getCategory());
        chips.getChildren().add(chip(task.getCategory(), IconKind.TAG, categoryColor, ""));
        LocalDateTime now = LocalDateTime.now();
        String due = dueText(task, now);
        if (due != null) {
            boolean overdue = task.isOverdue(now);
            boolean today = task.getDueDate() != null && task.getDueDate().equals(now.toLocalDate())
                    && task.getStatus() != TaskStatus.COMPLETED;
            Color color = overdue ? Color.web("#FF5C7A") : today ? Color.web("#FFB84D") : Color.web("#8E9AFF");
            chips.getChildren().add(chip((overdue ? "Overdue \u00B7 " : "") + due,
                    task.getDueDate() == null ? IconKind.CLOCK : IconKind.CALENDAR, color,
                    overdue ? "chip-overdue" : ""));
        }
        chips.setVisible(true);
    }

    private static Label chip(String text, IconKind icon, Color color, String extraClass) {
        Label label = new Label(text);
        label.setGraphic(Icons.vector(icon, 12, color));
        label.setGraphicTextGap(6);
        label.getStyleClass().add("chip");
        if (!extraClass.isEmpty()) {
            label.getStyleClass().add(extraClass);
        }
        label.setStyle("-fx-background-color: " + CategoryStyle.rgba(color, 0.16) + ";"
                + "-fx-border-color: " + CategoryStyle.rgba(color, 0.45) + ";");
        return label;
    }

    private static String dueText(Task task, LocalDateTime now) {
        LocalDate date = task.getDueDate();
        String time = task.getDueTime() == null ? null : task.getDueTime().toString();
        if (date == null) {
            return time;
        }
        String day;
        if (date.equals(now.toLocalDate())) {
            day = "Today";
        } else if (date.equals(now.toLocalDate().plusDays(1))) {
            day = "Tomorrow";
        } else {
            day = date.format(date.getYear() == now.getYear()
                    ? DateTimeFormatter.ofPattern("EEE, MMM d", Locale.ENGLISH)
                    : DateTimeFormatter.ofPattern("MMM d yyyy", Locale.ENGLISH));
        }
        return time == null ? day : day + ", " + time;
    }

    private void buildThumbnails() {
        thumbs.getChildren().clear();
        int shown = 0;
        for (String name : task.getAttachments()) {
            if (shown == 4) {
                Label more = new Label("+" + (task.getAttachments().size() - 4));
                more.getStyleClass().addAll("muted", "thumb-more");
                thumbs.getChildren().add(more);
                break;
            }
            Image image = new Image(actions.attachmentFile(name).toUri().toString(), 240, 160, true, true, true);
            ImageView view = new ImageView(image);
            view.setFitWidth(120);
            view.setFitHeight(80);
            view.setPreserveRatio(true);
            StackPane frame = new StackPane(view);
            frame.getStyleClass().add("thumb");
            frame.setCursor(Cursor.HAND);
            frame.setOnMouseClicked(e -> actions.onPreview(this.task, name));
            Tooltip.install(frame, new Tooltip("Click to enlarge"));
            Animations.hoverScale(frame, 1.05);
            thumbs.getChildren().add(frame);
            shown++;
        }
        boolean has = !task.getAttachments().isEmpty();
        thumbs.setVisible(has);
        thumbs.setManaged(has);
    }

    private static String format(LocalDateTime time) {
        boolean sameYear = time.getYear() == LocalDateTime.now().getYear();
        return time.format(sameYear ? SAME_YEAR : OTHER_YEAR);
    }

    private void applyStatusLook(TaskStatus status, boolean animate) {
        Color color = StatusStyle.color(status);
        Color softFill = color.deriveColor(0, 1, 1, 0.18);
        boolean done = status == TaskStatus.COMPLETED;
        titleLabel.getStyleClass().remove("task-title-done");
        if (done) {
            titleLabel.getStyleClass().add("task-title-done");
        }
        javafx.scene.Node icon = Icons.create(StatusStyle.icon(status), 22, color);
        if (statusButton.getChildren().size() > 1) {
            statusButton.getChildren().remove(1, statusButton.getChildren().size());
        }
        statusButton.getChildren().add(icon);
        disc.setStroke(color);
        double targetOpacity = done ? 0.78 : 1.0;
        if (animate) {
            new FillTransition(Duration.millis(300), accent, (Color) accent.getFill(), color).play();
            new FillTransition(Duration.millis(300), disc, (Color) disc.getFill(), softFill).play();
            new Timeline(new KeyFrame(Duration.millis(300),
                    new KeyValue(body.opacityProperty(), targetOpacity, Animations.EASE_OUT))).play();
            Animations.popIn(icon, 360);
        } else {
            accent.setFill(color);
            disc.setFill(softFill);
            body.setOpacity(targetOpacity);
        }
    }

    private void hover(boolean in) {
        new Timeline(new KeyFrame(Duration.millis(190),
                new KeyValue(body.translateYProperty(), in ? -3 : 0, Animations.EASE_OUT),
                new KeyValue(shadow.radiusProperty(), in ? 30 : 18, Animations.EASE_OUT),
                new KeyValue(shadow.offsetYProperty(), in ? 12 : 6, Animations.EASE_OUT))).play();
    }

    /**
     * Returns the actions receiver, for tests.
     *
     * @return the actions
     */
    TaskCardActions getActions() {
        return actions;
    }
}
