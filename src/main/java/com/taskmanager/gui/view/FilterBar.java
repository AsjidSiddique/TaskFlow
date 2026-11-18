package com.taskmanager.gui.view;

import com.taskmanager.gui.controller.TaskController;
import com.taskmanager.gui.controller.TaskController.TaskFilter;
import com.taskmanager.gui.util.IconKind;
import com.taskmanager.gui.util.Icons;
import com.taskmanager.model.TaskModels.DateFilter;
import com.taskmanager.model.TaskModels.TaskQuery;
import com.taskmanager.model.TaskModels.TaskSort;
import com.taskmanager.model.TaskModels.TimeFilter;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * The row of filter lists above the task list: status, category, due date, due time and sort order.
 * It wraps onto several lines when the window is narrow. It only reports choices to the controller
 * and shows what the controller tells it.
 *
 * @author Asjid Siddique (30-C)
 */
public class FilterBar extends FlowPane {

    private static final String ALL_CATEGORIES = "All categories";

    private final TaskController controller;
    private final ComboBox<TaskFilter> statusBox = new ComboBox<>();
    private final ComboBox<String> categoryBox = new ComboBox<>();
    private final ComboBox<DateFilter> dateBox = new ComboBox<>();
    private final ComboBox<TimeFilter> timeBox = new ComboBox<>();
    private final ComboBox<TaskSort> sortBox = new ComboBox<>();
    private final Button clear = new Button("Clear filters");
    private boolean updating;

    /**
     * Creates the bar.
     *
     * @param controller the presenter that receives the choices
     */
    public FilterBar(TaskController controller) {
        super(10, 8);
        this.controller = controller;
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(0, 0, 4, 0));
        getStyleClass().add("filter-bar");

        statusBox.setItems(FXCollections.observableArrayList(TaskFilter.values()));
        statusBox.setConverter(converter(f -> f == TaskFilter.ALL ? "All statuses" : f.getLabel()));
        statusBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                controller.setFilter(b);
            }
        });

        categoryBox.setItems(FXCollections.observableArrayList(ALL_CATEGORIES));
        categoryBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                controller.setCategory(ALL_CATEGORIES.equals(b) ? null : b);
            }
        });

        dateBox.setItems(FXCollections.observableArrayList(DateFilter.values()));
        dateBox.setConverter(converter(DateFilter::getLabel));
        dateBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                controller.setDateFilter(b);
            }
        });

        timeBox.setItems(FXCollections.observableArrayList(TimeFilter.values()));
        timeBox.setConverter(converter(TimeFilter::getLabel));
        timeBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                controller.setTimeFilter(b);
            }
        });

        sortBox.setItems(FXCollections.observableArrayList(TaskSort.values()));
        sortBox.setConverter(converter(f -> "Sort: " + f.getLabel()));
        sortBox.valueProperty().addListener((o, a, b) -> {
            if (!updating && b != null) {
                controller.setSort(b);
            }
        });

        clear.getStyleClass().add("btn-link");
        clear.setGraphic(Icons.vector(IconKind.CLOSE, 11, null));
        clear.setGraphicTextGap(6);
        clear.setOnAction(e -> controller.clearFilters());
        clear.setVisible(false);
        clear.setManaged(false);

        getChildren().addAll(
                wrap(IconKind.LIST, statusBox, 150),
                wrap(IconKind.TAG, categoryBox, 160),
                wrap(IconKind.CALENDAR, dateBox, 150),
                wrap(IconKind.CLOCK, timeBox, 140),
                wrap(IconKind.FILTER, sortBox, 170),
                clear);

        setQuery(TaskQuery.all());
        setStatus(TaskFilter.ALL);
    }

    private static <T> StringConverter<T> converter(Function<T, String> label) {
        return new StringConverter<>() {
            @Override
            public String toString(T value) {
                return value == null ? "" : label.apply(value);
            }

            @Override
            public T fromString(String text) {
                return null;
            }
        };
    }

    private static <T> HBox wrap(IconKind icon, ComboBox<T> box, double width) {
        box.getStyleClass().add("tf-combo");
        box.setPrefWidth(width);
        box.setMinWidth(width);
        box.setVisibleRowCount(8);
        box.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : box.getConverter() == null
                        ? String.valueOf(item) : box.getConverter().toString(item));
            }
        });
        HBox h = new HBox(8, Icons.create(icon, 16, null), box);
        h.setAlignment(Pos.CENTER_LEFT);
        return h;
    }

    /**
     * Shows the chosen status.
     *
     * @param filter the status filter
     */
    public void setStatus(TaskFilter filter) {
        updating = true;
        statusBox.setValue(filter);
        updating = false;
    }

    /**
     * Shows the active query.
     *
     * @param query the current filters and sort order
     */
    public void setQuery(TaskQuery query) {
        updating = true;
        categoryBox.setValue(query.category() == null ? ALL_CATEGORIES : matchCategory(query.category()));
        dateBox.setValue(query.dateFilter());
        timeBox.setValue(query.timeFilter());
        sortBox.setValue(query.sort());
        statusBox.setValue(TaskFilter.fromStatus(query.status()));
        boolean any = query.isFiltering();
        clear.setVisible(any);
        clear.setManaged(any);
        updating = false;
    }

    private String matchCategory(String name) {
        for (String item : categoryBox.getItems()) {
            if (item.equalsIgnoreCase(name)) {
                return item;
            }
        }
        return name;
    }

    /**
     * Updates the list of categories to choose from.
     *
     * @param names all category names
     */
    public void setCategories(List<String> names) {
        updating = true;
        String keep = categoryBox.getValue();
        List<String> items = new ArrayList<>();
        items.add(ALL_CATEGORIES);
        items.addAll(names);
        categoryBox.setItems(FXCollections.observableArrayList(items));
        categoryBox.setValue(keep == null || !items.contains(keep) ? ALL_CATEGORIES : keep);
        updating = false;
    }

    TaskController getController() {
        return controller;
    }
}
