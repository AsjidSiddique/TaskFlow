package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.gui.controller.TaskController.TaskFilter;
import com.taskmanager.gui.util.CategoryStyle;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import com.taskmanager.gui.util.Theme;
import com.taskmanager.gui.view.component.LogoNode;
import com.taskmanager.gui.view.component.StatsDonut;
import com.taskmanager.gui.view.component.ToggleSwitch;
import com.taskmanager.model.TaskModels.TaskStatistics;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * The left column: brand, status navigation with counters, category chips, the progress ring and
 * the theme switch. On small windows it shrinks to a narrow rail that only shows icons.
 *
 * @author Asjid Siddique (30-C)
 */
public class SidebarView extends VBox {

    private static final double ITEM_HEIGHT = 46;
    private static final double ITEM_GAP = 6;
    private static final double FULL_WIDTH = 268;
    private static final double RAIL_WIDTH = 78;

    private final Map<TaskFilter, Label> badges = new EnumMap<>(TaskFilter.class);
    private final Map<TaskFilter, HBox> items = new EnumMap<>(TaskFilter.class);
    private final Map<TaskFilter, Label> labels = new EnumMap<>(TaskFilter.class);
    private final Region highlight = new Region();
    private final StatsDonut donut = new StatsDonut();
    private final Label doneSummary = new Label("No tasks yet");
    private final ToggleSwitch themeSwitch;
    private final Consumer<TaskFilter> onFilter;
    private final Consumer<String> onCategory;
    private final VBox brandTexts = new VBox(0);
    private final VBox progressPanel = new VBox(12);
    private final VBox categoryPanel = new VBox(12);
    private final FlowPane categoryChips = new FlowPane(8, 8);
    private final HBox themeRow = new HBox(10);
    private final Label themeLabel = new Label("Dark mode");
    private final Node themeIcon = Icons.create(IconKind.THEME, 20, null);
    private TaskFilter selected = TaskFilter.ALL;
    private String selectedCategory;
    private Map<String, Integer> lastCounts = Map.of();
    private boolean compact;

    /**
     * Creates the sidebar.
     *
     * @param initialTheme  the theme at start
     * @param onFilter      called with the status filter the user clicked
     * @param onCategory    called with the category the user clicked, or null to clear it
     * @param onThemeToggle called when the theme switch is used
     */
    public SidebarView(Theme initialTheme, Consumer<TaskFilter> onFilter, Consumer<String> onCategory,
                       Runnable onThemeToggle) {
        this.onFilter = onFilter;
        this.onCategory = onCategory;
        getStyleClass().add("sidebar");
        setSpacing(18);
        setPrefWidth(FULL_WIDTH);
        setMinWidth(FULL_WIDTH);
        setMaxWidth(FULL_WIDTH);

        themeSwitch = new ToggleSwitch(initialTheme == Theme.DARK);
        themeSwitch.setOnToggle(on -> onThemeToggle.run());

        VBox center = new VBox(22, buildNavigation(), buildCategoryPanel(), buildProgressPanel());
        center.setPadding(new Insets(0, 2, 6, 0));
        ScrollPane scroll = new ScrollPane(center);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.getStyleClass().add("list-scroll");
        VBox.setVgrow(scroll, Priority.ALWAYS);

        getChildren().addAll(buildBrand(), scroll, buildFooter());
    }

    private HBox buildBrand() {
        LogoNode logo = new LogoNode(44);
        Label name = new Label("TaskFlow");
        name.getStyleClass().add("brand-name");
        Label tag = new Label("Task Management");
        tag.getStyleClass().addAll("muted", "brand-tag");
        brandTexts.getChildren().addAll(name, tag);
        HBox box = new HBox(12, logo, brandTexts);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setPadding(new Insets(0, 0, 6, 4));
        brandBox = box;
        return box;
    }

    private HBox brandBox;

    private StackPane buildNavigation() {
        highlight.getStyleClass().add("nav-highlight");
        highlight.setPrefHeight(ITEM_HEIGHT);
        highlight.setMinHeight(ITEM_HEIGHT);
        highlight.setMaxHeight(ITEM_HEIGHT);
        highlight.setMouseTransparent(true);

        VBox list = new VBox(ITEM_GAP);
        addItem(list, TaskFilter.ALL, IconKind.LIST);
        addItem(list, TaskFilter.PENDING, IconKind.PENDING);
        addItem(list, TaskFilter.IN_PROGRESS, IconKind.PROGRESS);
        addItem(list, TaskFilter.COMPLETED, IconKind.DONE);

        StackPane nav = new StackPane(highlight, list);
        nav.setAlignment(Pos.TOP_LEFT);
        StackPane.setAlignment(highlight, Pos.TOP_LEFT);
        select(TaskFilter.ALL, false);
        return nav;
    }

    private void addItem(VBox list, TaskFilter filter, IconKind icon) {
        Label label = new Label(filter.getLabel());
        label.getStyleClass().add("nav-label");
        labels.put(filter, label);
        Label badge = new Label("0");
        badge.getStyleClass().add("nav-badge");
        badges.put(filter, badge);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox item = new HBox(12, Icons.create(icon, 20, null), label, spacer, badge);
        item.getStyleClass().add("nav-item");
        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(0, 14, 0, 14));
        item.setPrefHeight(ITEM_HEIGHT);
        item.setMinHeight(ITEM_HEIGHT);
        item.setMaxHeight(ITEM_HEIGHT);
        item.setCursor(Cursor.HAND);
        item.setOnMouseClicked(e -> {
            select(filter, true);
            onFilter.accept(filter);
        });
        Tooltip.install(item, new Tooltip(filter.getLabel()));
        items.put(filter, item);
        list.getChildren().add(item);
    }

    private VBox buildCategoryPanel() {
        Label title = new Label("Categories");
        title.getStyleClass().add("panel-title");
        categoryPanel.getStyleClass().add("panel");
        categoryPanel.getChildren().addAll(title, categoryChips);
        categoryPanel.setManaged(false);
        categoryPanel.setVisible(false);
        return categoryPanel;
    }

    private VBox buildProgressPanel() {
        Label title = new Label("Progress");
        title.getStyleClass().add("panel-title");
        doneSummary.getStyleClass().add("muted");
        progressPanel.getChildren().addAll(title, donut, doneSummary);
        progressPanel.getStyleClass().add("panel");
        progressPanel.setAlignment(Pos.CENTER);
        title.setMaxWidth(Double.MAX_VALUE);
        return progressPanel;
    }

    private HBox buildFooter() {
        themeLabel.getStyleClass().add("nav-label");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        themeRow.getChildren().addAll(themeIcon, themeLabel, spacer, themeSwitch);
        themeRow.setAlignment(Pos.CENTER_LEFT);
        themeRow.getStyleClass().add("theme-row");
        themeRow.setPadding(new Insets(10, 14, 10, 14));
        return themeRow;
    }

    /**
     * Selects a status in the navigation.
     *
     * @param filter  the status filter
     * @param animate true to slide the highlight
     */
    public final void select(TaskFilter filter, boolean animate) {
        selected = filter;
        for (Map.Entry<TaskFilter, HBox> entry : items.entrySet()) {
            entry.getValue().getStyleClass().remove("nav-item-selected");
            if (entry.getKey() == filter) {
                entry.getValue().getStyleClass().add("nav-item-selected");
            }
        }
        double y = filter.ordinal() * (ITEM_HEIGHT + ITEM_GAP);
        if (animate) {
            new Timeline(new KeyFrame(Duration.millis(380),
                    new KeyValue(highlight.translateYProperty(), y, Animations.BACK_OUT))).play();
        } else {
            highlight.setTranslateY(y);
        }
    }

    /**
     * Returns the selected status filter.
     *
     * @return the filter
     */
    public TaskFilter getSelected() {
        return selected;
    }

    /**
     * Updates the counters and the progress ring.
     *
     * @param stats the statistics of all tasks
     */
    public void setStatistics(TaskStatistics stats) {
        setBadge(TaskFilter.ALL, stats.total());
        setBadge(TaskFilter.PENDING, stats.pending());
        setBadge(TaskFilter.IN_PROGRESS, stats.inProgress());
        setBadge(TaskFilter.COMPLETED, stats.completed());
        donut.setStatistics(stats);
        doneSummary.setText(stats.total() == 0 ? "No tasks yet"
                : stats.completed() + " of " + stats.total() + " tasks done");
    }

    private void setBadge(TaskFilter filter, int value) {
        Label badge = badges.get(filter);
        String text = String.valueOf(value);
        if (!text.equals(badge.getText())) {
            badge.setText(text);
            Animations.pulse(badge, 1.25);
        }
        Tooltip.install(items.get(filter), new Tooltip(filter.getLabel() + " (" + value + ")"));
    }

    /**
     * Shows the category chips.
     *
     * @param counts   number of tasks per used category
     * @param selected the category that is currently filtered, or null
     */
    public void setCategories(Map<String, Integer> counts, String selected) {
        this.lastCounts = counts;
        this.selectedCategory = selected;
        categoryChips.getChildren().clear();
        List<String> names = new ArrayList<>(counts.keySet());
        if (selected != null && names.stream().noneMatch(n -> n.equalsIgnoreCase(selected))) {
            names.add(selected);
        }
        for (String name : names) {
            int count = counts.getOrDefault(name, 0);
            boolean on = selected != null && selected.equalsIgnoreCase(name);
            Circle dot = new Circle(4.5, CategoryStyle.color(name));
            Label text = new Label(name);
            text.getStyleClass().add("cat-chip-text");
            Label number = new Label(String.valueOf(count));
            number.getStyleClass().add("cat-chip-count");
            HBox chip = new HBox(6, dot, text, number);
            chip.setAlignment(Pos.CENTER_LEFT);
            chip.getStyleClass().add("cat-chip");
            if (on) {
                chip.getStyleClass().add("cat-chip-selected");
            }
            chip.setCursor(Cursor.HAND);
            chip.setOnMouseClicked(e -> onCategory.accept(on ? null : name));
            categoryChips.getChildren().add(chip);
        }
        boolean show = !names.isEmpty() && !compact;
        categoryPanel.setManaged(show);
        categoryPanel.setVisible(show);
    }

    /**
     * Switches between the full sidebar and the narrow icon rail.
     *
     * @param rail true to show only icons
     */
    public void setCompact(boolean rail) {
        if (rail == compact) {
            return;
        }
        compact = rail;
        double width = rail ? RAIL_WIDTH : FULL_WIDTH;
        getStyleClass().remove("sidebar-rail");
        if (rail) {
            getStyleClass().add("sidebar-rail");
        }
        brandTexts.setManaged(!rail);
        brandTexts.setVisible(!rail);
        brandBox.setAlignment(rail ? Pos.CENTER : Pos.CENTER_LEFT);
        brandBox.setPadding(rail ? Insets.EMPTY : new Insets(0, 0, 6, 4));
        for (TaskFilter f : TaskFilter.values()) {
            labels.get(f).setManaged(!rail);
            labels.get(f).setVisible(!rail);
            badges.get(f).setManaged(!rail);
            badges.get(f).setVisible(!rail);
            HBox item = items.get(f);
            item.setAlignment(rail ? Pos.CENTER : Pos.CENTER_LEFT);
            item.setPadding(rail ? Insets.EMPTY : new Insets(0, 14, 0, 14));
        }
        progressPanel.setManaged(!rail);
        progressPanel.setVisible(!rail);
        themeLabel.setManaged(!rail);
        themeLabel.setVisible(!rail);
        themeIcon.setManaged(!rail);
        themeIcon.setVisible(!rail);
        themeRow.setAlignment(rail ? Pos.CENTER : Pos.CENTER_LEFT);
        themeRow.setPadding(rail ? new Insets(10, 0, 10, 0) : new Insets(10, 14, 10, 14));
        setCategories(lastCounts, selectedCategory);
        new Timeline(new KeyFrame(Duration.millis(280),
                new KeyValue(prefWidthProperty(), width, Animations.EASE_OUT),
                new KeyValue(minWidthProperty(), width, Animations.EASE_OUT),
                new KeyValue(maxWidthProperty(), width, Animations.EASE_OUT))).play();
    }

    /** Slides the sidebar in when the program starts. */
    public void playIntro() {
        Animations.slideIn(this, -60, 620, 0);
    }
}
