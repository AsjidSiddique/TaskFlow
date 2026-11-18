package com.taskmanager.gui.controller;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.exception.TaskExceptions.TaskManagerException;
import com.taskmanager.exception.TaskExceptions.TaskNotFoundException;
import com.taskmanager.exception.TaskExceptions.ValidationException;
import com.taskmanager.model.TaskModels.DateFilter;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskDraft;
import com.taskmanager.model.TaskModels.TaskQuery;
import com.taskmanager.model.TaskModels.TaskSort;
import com.taskmanager.model.TaskModels.TaskStatistics;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.model.TaskModels.TimeFilter;
import com.taskmanager.repository.TaskFile.AttachmentStore;
import com.taskmanager.service.TaskService.TaskChangeEvent;
import com.taskmanager.service.TaskService.TaskChangeListener;
import com.taskmanager.service.TaskService;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Presenter between the JavaFX views and the {@link TaskService}.
 * <p>
 * Views call the operation methods; this class catches the checked exceptions of the
 * core, turns them into {@link OperationResult}s and messages, and pushes fresh data to
 * the {@link TaskView} whenever the service reports a change.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskController implements TaskChangeListener {

    private final TaskService service;
    private TaskView view;
    private final AttachmentStore attachments;
    private TaskFilter filter = TaskFilter.ALL;
    private TaskQuery query = TaskQuery.all();

    /**
     * Creates a controller and registers it as observer of the service.
     *
     * @param service the business layer
     */
    public TaskController(TaskService service, AttachmentStore attachments) {
        this.service = Objects.requireNonNull(service, "service");
        this.attachments = Objects.requireNonNull(attachments, "attachments");
        this.service.addListener(this);
    }

    /**
     * Connects the view.
     *
     * @param view the user interface
     */
    public void attach(TaskView view) {
        this.view = Objects.requireNonNull(view, "view");
    }

    /** Loads the saved tasks and shows them. Storage problems are reported as a message. */
    public void start() {
        view.onFilterChanged(filter);
        view.onQueryChanged(query);
        try {
            service.load();
        } catch (StorageException e) {
            view.onMessage(MessageType.ERROR, e.getMessage());
            refresh(null);
        }
    }

    /**
     * Creates a task.
     *
     * @param draft all values entered in the form
     * @return the result; invalid input names the field
     */
    public OperationResult createTask(TaskDraft draft) {
        try {
            Task task = service.addTask(draft);
            view.onMessage(MessageType.SUCCESS, "Task added: " + shorten(task.getTitle()));
            return OperationResult.ok();
        } catch (ValidationException e) {
            return OperationResult.invalid(e.getField(), e.getMessage());
        } catch (TaskManagerException e) {
            return fail(e);
        }
    }

    /**
     * Changes a task.
     *
     * @param id    the task id
     * @param draft the new values
     * @return the outcome, with the field name when a value was invalid
     */
    public OperationResult updateTask(long id, TaskDraft draft) {
        try {
            Task before = service.getTask(id);
            Task task = service.updateTask(id, draft);
            for (String name : before.getAttachments()) {
                if (!task.getAttachments().contains(name)) {
                    attachments.delete(name);
                }
            }
            view.onMessage(MessageType.SUCCESS, "Task updated: " + shorten(task.getTitle()));
            return OperationResult.ok();
        } catch (ValidationException e) {
            return OperationResult.invalid(e.getField(), e.getMessage());
        } catch (TaskManagerException e) {
            return fail(e);
        }
    }

    public OperationResult changeStatus(long id, TaskStatus status) {
        try {
            Task task = service.changeStatus(id, status);
            view.onMessage(MessageType.INFO, shorten(task.getTitle()) + " is now " + status.getLabel());
            return OperationResult.ok();
        } catch (TaskManagerException e) {
            return fail(e);
        }
    }

    /**
     * Deletes a task.
     *
     * @param id the task id
     * @return the result
     */
    public OperationResult deleteTask(long id) {
        try {
            Task task = service.deleteTask(id);
            task.getAttachments().forEach(attachments::delete);
            view.onMessage(MessageType.SUCCESS, "Task deleted: " + shorten(task.getTitle()));
            return OperationResult.ok();
        } catch (TaskManagerException e) {
            return fail(e);
        }
    }

    /**
     * Looks up a task.
     *
     * @param id the task id
     * @return the task, empty when it does not exist
     */
    public Optional<Task> findTask(long id) {
        try {
            return Optional.of(service.getTask(id));
        } catch (TaskNotFoundException e) {
            return Optional.empty();
        }
    }

    /**
     * Selects a status filter and refreshes the view.
     *
     * @param newFilter the filter
     */
    public void setFilter(TaskFilter newFilter) {
        if (newFilter == filter) {
            return;
        }
        filter = newFilter;
        query = query.withStatus(newFilter.getStatus());
        view.onFilterChanged(filter);
        view.onQueryChanged(query);
        refresh(null);
    }

    /**
     * Changes the search text.
     *
     * @param text the text, null or blank for none
     */
    public void setSearchText(String text) {
        TaskQuery next = query.withText(text);
        if (next.equals(query)) {
            return;
        }
        query = next;
        view.onQueryChanged(query);
        refresh(null);
    }

    /**
     * Filters by category.
     *
     * @param category the category name, null for all categories
     */
    public void setCategory(String category) {
        apply(query.withCategory(category));
    }

    /**
     * Filters by due date.
     *
     * @param value the date filter
     */
    public void setDateFilter(DateFilter value) {
        apply(query.withDateFilter(value));
    }

    /**
     * Filters by due time of day.
     *
     * @param value the time filter
     */
    public void setTimeFilter(TimeFilter value) {
        apply(query.withTimeFilter(value));
    }

    /**
     * Changes the order of the list.
     *
     * @param value the sort order
     */
    public void setSort(TaskSort value) {
        apply(query.withSort(value));
    }

    /** Removes every filter (status, category, date, time and search text); the sort order stays. */
    public void clearFilters() {
        TaskFilter old = filter;
        filter = TaskFilter.ALL;
        query = TaskQuery.all().withSort(query.sort());
        if (old != filter) {
            view.onFilterChanged(filter);
        }
        view.onQueryChanged(query);
        refresh(null);
    }

    private void apply(TaskQuery next) {
        if (next.equals(query)) {
            return;
        }
        query = next;
        view.onQueryChanged(query);
        refresh(null);
    }

    /**
     * Returns the active query.
     *
     * @return the current filters and sort order
     */
    public TaskQuery getQuery() {
        return query;
    }

    /**
     * Returns all category names for the task form.
     *
     * @return predefined categories first, then the user's own
     */
    public List<String> categories() {
        return service.getCategories();
    }

    /**
     * Stores a screenshot taken in the task form.
     *
     * @param png the PNG bytes
     * @return the stored file name, or null when saving failed (an error message is shown)
     */
    public String saveScreenshot(byte[] png) {
        try {
            return attachments.savePng(png);
        } catch (StorageException e) {
            view.onMessage(MessageType.ERROR, e.getMessage());
            return null;
        }
    }

    /**
     * Shows a message to the user, for errors that happen outside of an operation.
     *
     * @param type the kind of message
     * @param text the text
     */
    public void reportMessage(MessageType type, String text) {
        view.onMessage(type, text);
    }

    /**
     * Returns the file of an attachment.
     *
     * @param name the stored file name
     * @return the path of the image file
     */
    public Path attachmentPath(String name) {
        return attachments.resolve(name);
    }

    /**
     * Deletes a screenshot that was taken in a form that was then cancelled.
     *
     * @param name the stored file name
     */
    public void discardAttachment(String name) {
        attachments.delete(name);
    }

    public TaskFilter getFilter() {
        return filter;
    }

    @Override
    public void onTaskChanged(TaskChangeEvent event) {
        refresh(event);
    }

    private void refresh(TaskChangeEvent cause) {
        List<Task> visible = service.search(query);
        view.onCategoriesChanged(service.getCategories(), service.getCategoryCounts());
        view.onTasksChanged(visible, cause, service.getAllTasks().size());
        view.onStatisticsChanged(service.getStatistics());
    }

    private OperationResult fail(TaskManagerException e) {
        view.onMessage(MessageType.ERROR, e.getMessage());
        return OperationResult.failure(e.getMessage());
    }

    private static String shorten(String text) {
        return text.length() > 36 ? text.substring(0, 35) + "\u2026" : text;
    }

    /**
     * Result of an operation requested by the view.
     *
     * @param success true when the operation worked
     * @param field   name of the invalid input field, or null when the problem is not about one field
     * @param message explanation when the operation failed, otherwise null
     * @author Asjid Siddique (30-C)
     */
    public static record OperationResult(boolean success, String field, String message) {

        /**
         * Creates a successful result.
         *
         * @return a result with success set
         */
        public static OperationResult ok() {
            return new OperationResult(true, null, null);
        }

        /**
         * Creates a result for invalid input.
         *
         * @param field   the invalid field
         * @param message explanation for the user
         * @return a failed result that names the field
         */
        public static OperationResult invalid(String field, String message) {
            return new OperationResult(false, field, message);
        }

        /**
         * Creates a result for any other failure.
         *
         * @param message explanation for the user
         * @return a failed result without a field
         */
        public static OperationResult failure(String message) {
            return new OperationResult(false, null, message);
        }
    }

    /**
     * Filter choices of the sidebar: all tasks or one status.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum TaskFilter {

        /** No status filter. */
        ALL("All Tasks", null),
        /** Only pending tasks. */
        PENDING("Pending", TaskStatus.PENDING),
        /** Only tasks in progress. */
        IN_PROGRESS("In Progress", TaskStatus.IN_PROGRESS),
        /** Only completed tasks. */
        COMPLETED("Completed", TaskStatus.COMPLETED);

        private final String label;
        private final TaskStatus status;

        TaskFilter(String label, TaskStatus status) {
            this.label = label;
            this.status = status;
        }

        /**
         * Returns the display name.
         *
         * @return the label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns the status this filter selects.
         *
         * @return the status, or null for ALL
         */
        public TaskStatus getStatus() {
            return status;
        }

        /**
         * Finds the filter that belongs to a status.
         *
         * @param status the status, null for all tasks
         * @return the matching filter
         */
        public static TaskFilter fromStatus(TaskStatus status) {
            for (TaskFilter f : values()) {
                if (f.status == status) {
                    return f;
                }
            }
            return ALL;
        }
    }

    /**
     * Kind of feedback message shown to the user as a toast.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum MessageType {
        /** An operation worked. */
        SUCCESS,
        /** An operation failed. */
        ERROR,
        /** Neutral information. */
        INFO
    }

    /**
     * What the presenter needs from a user interface. The controller only knows this
     * interface, so any other view (or a test double) could replace the JavaFX one.
     *
     * @author Asjid Siddique (30-C)
     */
    public static interface TaskView {

        /**
         * Shows the tasks that match the current filter and search text.
         *
         * @param visibleTasks tasks to show, newest first
         * @param cause        the change that caused the update, null when only filter or search changed
         * @param totalTasks   number of all tasks, regardless of the filter
         */
        void onTasksChanged(List<Task> visibleTasks, TaskChangeEvent cause, int totalTasks);

        /**
         * Shows new statistics.
         *
         * @param statistics the current counters
         */
        void onStatisticsChanged(TaskStatistics statistics);

        /**
         * Shows the selected filter.
         *
         * @param filter the active filter
         */
        void onFilterChanged(TaskFilter filter);

        /**
         * Shows a short message to the user.
         *
         * @param type kind of message
         * @param text the text
         */
        void onMessage(MessageType type, String text);

        /**
         * Called when category, date, time, sort or text filters changed, so that the filter widgets can follow.
         *
         * @param query the active query
         */
        void onQueryChanged(TaskQuery query);

        /**
         * Called when the set of categories or their counts changed.
         *
         * @param names  all known category names (predefined first)
         * @param counts number of tasks per used category
         */
        void onCategoriesChanged(List<String> names, Map<String, Integer> counts);
    }
}
