package com.taskmanager.gui.view.dialog;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.controller.TaskController.MessageType;
import com.taskmanager.gui.controller.TaskController.OperationResult;
import com.taskmanager.gui.controller.TaskController;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import com.taskmanager.gui.util.RichText;
import com.taskmanager.gui.util.ScreenshotService;
import com.taskmanager.gui.view.component.RichToolbar;
import com.taskmanager.gui.view.component.SegmentedStatusControl;
import com.taskmanager.model.TaskModels.Categories;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskDraft;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.service.TaskSaver.TaskValidator;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * The form for creating and editing a task: title, formatted notes with screenshots, category,
 * due date, due time and status. It only talks to the {@link TaskController}.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskFormDialog extends VBox {

    private static final DateTimeFormatter TIME_INPUT = DateTimeFormatter.ofPattern("H:mm");
    private static final String NO_TIME = "No time";

    private final TaskController controller;
    private final Task editing;
    private final Runnable close;

    private final TextField titleField = new TextField();
    private final TextArea descriptionArea = new TextArea();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final DatePicker datePicker = new DatePicker();
    private final ComboBox<String> timeBox = new ComboBox<>();
    private final Label titleError = new Label();
    private final Label descriptionError = new Label();
    private final Label metaError = new Label();
    private final Label titleCounter = new Label();
    private final Label descriptionCounter = new Label();
    private final VBox preview = new VBox(6);
    private final FlowPane attachmentStrip = new FlowPane(10, 10);
    private final SegmentedStatusControl statusControl;
    private final RichToolbar toolbar;
    private final List<String> attachments = new ArrayList<>();
    private final List<String> newlyTaken = new ArrayList<>();

    /**
     * Creates the form.
     *
     * @param controller the presenter that stores the task
     * @param editing    the task to edit, or null for a new task
     * @param close      called to close the dialog after saving
     */
    public TaskFormDialog(TaskController controller, Task editing, Runnable close) {
        this.controller = controller;
        this.editing = editing;
        this.close = close;

        getStyleClass().add("modal-card");
        setSpacing(14);
        setPrefWidth(620);
        setMaxHeight(USE_PREF_SIZE);

        statusControl = new SegmentedStatusControl(
                editing == null ? TaskStatus.PENDING : editing.getStatus(), 150, 32);
        toolbar = new RichToolbar(descriptionArea, this::takeScreenshot);

        VBox body = new VBox(16, buildTitleBlock(), buildNotesBlock(), buildMetaBlock(), buildStatusBlock());
        body.setPadding(new Insets(2, 4, 6, 2));
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("list-scroll");
        scroll.setMinHeight(140);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(buildHeader(), scroll, buildButtons());

        if (editing != null) {
            titleField.setText(editing.getTitle());
            descriptionArea.setText(editing.getDescription());
            categoryBox.setValue(editing.getCategory());
            datePicker.setValue(editing.getDueDate());
            timeBox.setValue(editing.getDueTime() == null ? NO_TIME : editing.getDueTime().toString());
            attachments.addAll(editing.getAttachments());
        } else {
            categoryBox.setValue(Categories.DEFAULT);
            timeBox.setValue(NO_TIME);
        }
        refreshAttachments();
        updateCounters();
        updatePreview();

        addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ENTER && e.isControlDown()) {
                submit();
                e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.B) {
                RichText.toggleMarker(descriptionArea, RichText.BOLD);
                e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.I) {
                RichText.toggleMarker(descriptionArea, RichText.ITALIC);
                e.consume();
            } else if (e.isControlDown() && e.getCode() == KeyCode.U) {
                RichText.toggleMarker(descriptionArea, RichText.UNDERLINE);
                e.consume();
            } else if (e.isControlDown() && e.isShiftDown() && e.getCode() == KeyCode.X) {
                RichText.toggleMarker(descriptionArea, RichText.STRIKE);
                e.consume();
            } else if (e.isControlDown() && e.isShiftDown() && e.getCode() == KeyCode.S) {
                takeScreenshot();
                e.consume();
            }
        });
    }

    private HBox buildHeader() {
        StackPane badge = new StackPane();
        Rectangle bg = new Rectangle(44, 44);
        bg.setArcWidth(16);
        bg.setArcHeight(16);
        bg.setFill(Color.web("#7C6CFF", 0.20));
        badge.getChildren().addAll(bg, Icons.vector(editing == null ? IconKind.ADD : IconKind.EDIT, 22,
                Color.web("#9C8FFF")));

        Label title = new Label(editing == null ? "New Task" : "Edit Task");
        title.getStyleClass().add("h2");
        Label sub = new Label(editing == null ? "What do you want to get done?" : "Update the details below");
        sub.getStyleClass().add("muted");
        VBox texts = new VBox(2, title, sub);

        Button closeBtn = new Button();
        closeBtn.setGraphic(Icons.vector(IconKind.CLOSE, 16, null));
        closeBtn.getStyleClass().add("icon-btn");
        closeBtn.setFocusTraversable(false);
        closeBtn.setOnAction(e -> cancel());
        Animations.hoverScale(closeBtn, 1.12);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(14, badge, texts, spacer, closeBtn);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private VBox buildTitleBlock() {
        Label label = new Label("Title");
        label.getStyleClass().add("field-label");
        titleField.setPromptText("e.g. Finish the Java lab report");
        titleField.getStyleClass().add("tf-input");
        titleField.textProperty().addListener((o, a, b) -> {
            clearError(titleField, titleError);
            updateCounters();
        });
        titleField.setOnAction(e -> descriptionArea.requestFocus());
        return new VBox(6, label, titleField, errorRow(titleError, titleCounter));
    }

    private VBox buildNotesBlock() {
        Label label = new Label("Notes (optional)");
        label.getStyleClass().add("field-label");

        descriptionArea.setPromptText("Add some details...  Use the buttons above to format the text.");
        descriptionArea.getStyleClass().add("tf-textarea");
        descriptionArea.setPrefRowCount(5);
        descriptionArea.setWrapText(true);
        descriptionArea.textProperty().addListener((o, a, b) -> {
            clearError(descriptionArea, descriptionError);
            updateCounters();
            updatePreview();
        });

        Label previewTitle = new Label("Preview");
        previewTitle.getStyleClass().addAll("muted", "preview-title");
        preview.getStyleClass().add("rich-preview");
        preview.getChildren().add(previewTitle);
        preview.setManaged(false);
        preview.setVisible(false);

        attachmentStrip.setManaged(false);
        attachmentStrip.setVisible(false);

        VBox editor = new VBox(0, toolbar, descriptionArea);
        editor.getStyleClass().add("editor-box");
        return new VBox(6, label, editor, errorRow(descriptionError, descriptionCounter), attachmentStrip, preview);
    }

    private VBox buildMetaBlock() {
        categoryBox.setEditable(true);
        categoryBox.setItems(FXCollections.observableArrayList(controller.categories()));
        categoryBox.getStyleClass().add("tf-combo");
        categoryBox.setPrefWidth(190);
        categoryBox.setVisibleRowCount(8);
        categoryBox.getEditor().textProperty().addListener((o, a, b) -> clearMetaError());

        datePicker.getStyleClass().add("tf-date");
        datePicker.setPromptText("No due date");
        datePicker.setPrefWidth(180);
        datePicker.valueProperty().addListener((o, a, b) -> clearMetaError());

        List<String> times = new ArrayList<>();
        times.add(NO_TIME);
        for (int h = 0; h < 24; h++) {
            times.add(String.format("%02d:00", h));
            times.add(String.format("%02d:30", h));
        }
        timeBox.setEditable(true);
        timeBox.setItems(FXCollections.observableArrayList(times));
        timeBox.getStyleClass().add("tf-combo");
        timeBox.setPrefWidth(130);
        timeBox.setVisibleRowCount(8);
        timeBox.getEditor().textProperty().addListener((o, a, b) -> clearMetaError());

        metaError.getStyleClass().add("field-error");
        metaError.setWrapText(true);
        metaError.setManaged(false);
        metaError.setVisible(false);

        FlowPane flow = new FlowPane(14, 12,
                group("Category", IconKind.TAG, categoryBox),
                group("Due date", IconKind.CALENDAR, datePicker),
                group("Due time", IconKind.CLOCK, timeBox));
        return new VBox(8, flow, metaError);
    }

    private static VBox group(String text, IconKind icon, Node control) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        label.setGraphic(Icons.create(icon, 14, null));
        label.setGraphicTextGap(6);
        return new VBox(6, label, control);
    }

    private VBox buildStatusBlock() {
        Label label = new Label("Status");
        label.getStyleClass().add("field-label");
        return new VBox(8, label, statusControl);
    }

    private HBox buildButtons() {
        Button cancel = new Button("Cancel");
        cancel.getStyleClass().add("btn-ghost");
        cancel.setOnAction(e -> cancel());
        Button save = new Button(editing == null ? "Add Task" : "Save Changes");
        save.getStyleClass().add("btn-primary");
        save.setDefaultButton(false);
        save.setOnAction(e -> submit());
        Animations.hoverScale(save, 1.05);
        Animations.hoverScale(cancel, 1.04);

        Label hint = new Label("Ctrl + Enter to save");
        hint.getStyleClass().add("faint");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(12, hint, spacer, cancel, save);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(8, 0, 0, 0));
        return row;
    }

    private HBox errorRow(Label error, Label counter) {
        error.getStyleClass().add("field-error");
        error.setManaged(false);
        error.setVisible(false);
        counter.getStyleClass().add("faint");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(error, spacer, counter);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    // ------------------------------------------------------------------ screenshots

    private void takeScreenshot() {
        Window window = getScene() == null ? null : getScene().getWindow();
        if (!(window instanceof Stage stage)) {
            return;
        }
        toolbar.setBusy(true);
        ScreenshotService.capture(stage, png -> {
            toolbar.setBusy(false);
            String name = controller.saveScreenshot(png);
            if (name != null) {
                attachments.add(name);
                newlyTaken.add(name);
                refreshAttachments();
            }
        }, message -> {
            toolbar.setBusy(false);
            controller.reportMessage(MessageType.ERROR, message);
        }, () -> toolbar.setBusy(false));
    }

    private void refreshAttachments() {
        attachmentStrip.getChildren().clear();
        for (String name : List.copyOf(attachments)) {
            Image image = new Image(controller.attachmentPath(name).toUri().toString(), 208, 136, true, true, true);
            ImageView view = new ImageView(image);
            view.setFitWidth(104);
            view.setFitHeight(68);
            view.setPreserveRatio(true);
            StackPane frame = new StackPane(view);
            frame.getStyleClass().add("thumb");
            frame.setPrefSize(112, 76);
            frame.setMaxSize(112, 76);

            Button remove = new Button();
            remove.setGraphic(Icons.vector(IconKind.CLOSE, 10, Color.WHITE));
            remove.getStyleClass().add("thumb-remove");
            remove.setFocusTraversable(false);
            remove.setTooltip(new Tooltip("Remove screenshot"));
            remove.setOnAction(e -> {
                attachments.remove(name);
                if (newlyTaken.remove(name)) {
                    controller.discardAttachment(name);
                }
                refreshAttachments();
            });
            StackPane.setAlignment(remove, Pos.TOP_RIGHT);
            frame.getChildren().add(remove);
            attachmentStrip.getChildren().add(frame);
            Animations.popIn(frame, 260);
        }
        boolean has = !attachments.isEmpty();
        attachmentStrip.setManaged(has);
        attachmentStrip.setVisible(has);
    }

    private void updatePreview() {
        String text = descriptionArea.getText();
        boolean has = !text.isBlank();
        preview.getChildren().removeIf(n -> !(n instanceof Label));
        if (has) {
            preview.getChildren().add(RichText.render(text, "rich-text", 14));
        }
        preview.setManaged(has);
        preview.setVisible(has);
    }

    // ------------------------------------------------------------------ saving

    /** Closes the form without saving; screenshots taken for it are deleted again. */
    public void cancel() {
        newlyTaken.forEach(controller::discardAttachment);
        newlyTaken.clear();
        close.run();
    }

    private void submit() {
        LocalDate date;
        try {
            String typed = datePicker.getEditor().getText();
            date = typed == null || typed.isBlank() ? null : datePicker.getConverter().fromString(typed);
        } catch (DateTimeParseException | NullPointerException e) {
            showMetaError("The due date is not valid. Pick a date from the calendar.");
            return;
        }
        LocalTime time;
        try {
            time = parseTime(timeBox.getEditor().getText());
        } catch (DateTimeParseException e) {
            showMetaError("The due time must look like 14:30 (hours:minutes).");
            Animations.shake(timeBox);
            return;
        }
        String category = categoryBox.getEditor().getText();

        TaskDraft draft = new TaskDraft(titleField.getText(), descriptionArea.getText(),
                statusControl.getStatus(), category, date, time, attachments);
        OperationResult result = editing == null
                ? controller.createTask(draft)
                : controller.updateTask(editing.getId(), draft);
        if (result.success()) {
            newlyTaken.clear();
            close.run();
            return;
        }
        switch (String.valueOf(result.field())) {
            case "title" -> showError(titleField, titleError, result.message());
            case "description" -> showError(descriptionArea, descriptionError, result.message());
            case "category" -> {
                showMetaError(result.message());
                Animations.shake(categoryBox);
            }
            default -> { }
        }
    }

    private static LocalTime parseTime(String text) {
        if (text == null || text.isBlank() || text.strip().equalsIgnoreCase(NO_TIME)) {
            return null;
        }
        return LocalTime.parse(text.strip(), TIME_INPUT);
    }

    private void showMetaError(String message) {
        metaError.setText(message);
        metaError.setManaged(true);
        metaError.setVisible(true);
    }

    private void clearMetaError() {
        metaError.setVisible(false);
        metaError.setManaged(false);
    }

    private void showError(Node field, Label label, String message) {
        label.setText(message);
        label.setManaged(true);
        label.setVisible(true);
        if (!field.getStyleClass().contains("input-error")) {
            field.getStyleClass().add("input-error");
        }
        Animations.shake(field);
        field.requestFocus();
    }

    private void clearError(Node field, Label label) {
        field.getStyleClass().remove("input-error");
        label.setVisible(false);
        label.setManaged(false);
    }

    private void updateCounters() {
        int titleLength = titleField.getText().strip().length();
        titleCounter.setText(titleLength + " / " + TaskValidator.MAX_TITLE_LENGTH);
        toggleWarning(titleCounter, titleLength > TaskValidator.MAX_TITLE_LENGTH);
        int descriptionLength = descriptionArea.getText().strip().length();
        descriptionCounter.setText(descriptionLength + " / " + TaskValidator.MAX_DESCRIPTION_LENGTH);
        toggleWarning(descriptionCounter, descriptionLength > TaskValidator.MAX_DESCRIPTION_LENGTH);
    }

    private static void toggleWarning(Label label, boolean over) {
        label.getStyleClass().remove("counter-over");
        if (over) {
            label.getStyleClass().add("counter-over");
        }
    }

    /** Puts the cursor into the title field. */
    public void focusFirst() {
        titleField.requestFocus();
        titleField.positionCaret(titleField.getText().length());
    }
}
