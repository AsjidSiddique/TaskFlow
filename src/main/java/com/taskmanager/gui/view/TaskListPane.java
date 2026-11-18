package com.taskmanager.gui.view;

import com.taskmanager.gui.anim.Animations;
import com.taskmanager.model.Task;
import com.taskmanager.service.TaskService.TaskChangeEvent;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Scrollable list of {@link TaskCard}s. Adding a task grows a new card in, deleting
 * collapses it, status changes recolour the card, and filtering fades the cards in one
 * after another.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskListPane extends StackPane {

    private final TaskCardActions actions;
    private final VBox cardsBox = new VBox();
    private final ScrollPane scroll = new ScrollPane(cardsBox);
    private final EmptyStateView emptyView;
    private final Map<Long, TaskCard> cards = new HashMap<>();

    /**
     * Creates the list.
     *
     * @param actions receives edit, delete and status requests of the cards
     * @param onCreate action for the call-to-action button of the empty state
     */
    public TaskListPane(TaskCardActions actions, Runnable onCreate) {
        this.actions = actions;
        cardsBox.setPadding(new Insets(6, 30, 30, 30));
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("list-scroll");
        emptyView = new EmptyStateView(onCreate);
        emptyView.setVisible(false);
        getChildren().addAll(scroll, emptyView);
    }

    /**
     * Updates the list.
     *
     * @param visible    tasks to show, newest first
     * @param cause      the change that caused the update; null or LOADED rebuilds the whole list
     * @param totalTasks number of all tasks, used to choose the empty-state message
     */
    public void showTasks(List<Task> visible, TaskChangeEvent cause, int totalTasks) {
        boolean full = cause == null || cause.type() == TaskChangeEvent.Type.LOADED;
        if (full) {
            rebuild(visible);
        } else {
            applyChange(visible, cause);
        }
        updateEmptyState(visible.isEmpty(), totalTasks > 0);
    }

    private void rebuild(List<Task> visible) {
        cardsBox.getChildren().clear();
        cards.clear();
        int index = 0;
        for (Task task : visible) {
            TaskCard card = new TaskCard(task, actions);
            cards.put(task.getId(), card);
            cardsBox.getChildren().add(card);
            if (index < 12) {
                Animations.riseIn(card, 28, 420, index * 55L);
            }
            index++;
        }
        scroll.setVvalue(0);
    }

    /**
     * Uses smaller margins on small windows.
     *
     * @param small true for a narrow window
     */
    public void setCompact(boolean small) {
        cardsBox.setPadding(small ? new Insets(4, 14, 20, 14) : new Insets(6, 30, 30, 30));
    }

    private void applyChange(List<Task> visible, TaskChangeEvent cause) {
        Set<Long> visibleIds = new HashSet<>();
        for (Task task : visible) {
            visibleIds.add(task.getId());
        }
        Iterator<Map.Entry<Long, TaskCard>> it = cards.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Long, TaskCard> entry = it.next();
            if (!visibleIds.contains(entry.getKey())) {
                TaskCard leaving = entry.getValue();
                it.remove();
                Animations.collapse(leaving, 360, 70, () -> cardsBox.getChildren().remove(leaving));
            }
        }
        long changedId = cause.task() == null ? -1 : cause.task().getId();
        for (int i = 0; i < visible.size(); i++) {
            Task task = visible.get(i);
            TaskCard existing = cards.get(task.getId());
            if (existing != null) {
                existing.update(task, task.getId() == changedId);
            } else {
                insertNewCard(task, i, visible);
            }
        }
        keepOrder(visible);
    }

    private void keepOrder(List<Task> visible) {
        List<javafx.scene.Node> wanted = new java.util.ArrayList<>();
        for (Task task : visible) {
            TaskCard card = cards.get(task.getId());
            if (card != null) {
                wanted.add(card);
            }
        }
        List<javafx.scene.Node> current = new java.util.ArrayList<>();
        for (javafx.scene.Node node : cardsBox.getChildren()) {
            if (cards.containsValue(node)) {
                current.add(node);
            }
        }
        if (!current.equals(wanted)) {
            for (javafx.scene.Node node : cardsBox.getChildren()) {
                if (!cards.containsValue(node)) {
                    wanted.add(node);
                }
            }
            cardsBox.getChildren().setAll(wanted);
        }
    }

    private void insertNewCard(Task task, int position, List<Task> visible) {
        TaskCard card = new TaskCard(task, actions);
        cards.put(task.getId(), card);
        int index = cardsBox.getChildren().size();
        for (int j = position + 1; j < visible.size(); j++) {
            TaskCard next = cards.get(visible.get(j).getId());
            if (next != null && cardsBox.getChildren().contains(next)) {
                index = cardsBox.getChildren().indexOf(next);
                break;
            }
        }
        cardsBox.getChildren().add(index, card);
        card.setOpacity(0);
        double width = Math.max(300, cardsBox.getWidth() - cardsBox.getPadding().getLeft()
                - cardsBox.getPadding().getRight());
        card.applyCss();
        double target = card.prefHeight(width);
        Animations.expand(card, target, 460);
        if (index == 0) {
            Platform.runLater(() -> scroll.setVvalue(0));
        }
    }

    private void updateEmptyState(boolean empty, boolean tasksExist) {
        if (empty) {
            emptyView.setFiltered(tasksExist);
            if (!emptyView.isVisible()) {
                emptyView.setVisible(true);
                Animations.fadeIn(emptyView, 420, 280);
            }
        } else if (emptyView.isVisible()) {
            emptyView.setVisible(false);
        }
    }
}
