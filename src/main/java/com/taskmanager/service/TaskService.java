package com.taskmanager.service;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.exception.TaskExceptions.TaskNotFoundException;
import com.taskmanager.exception.TaskExceptions.ValidationException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskDraft;
import com.taskmanager.model.TaskModels.TaskQuery;
import com.taskmanager.model.TaskModels.TaskStatistics;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.repository.TaskStorage;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * MAIN SERVICE: the single door the screens use. It keeps the tasks in memory and hands every
 * request to the helper that is responsible for it:
 * <ul>
 *   <li>{@link TaskSaver} - add, edit, change status, delete (writes tasks.txt)</li>
 *   <li>{@link TaskRetriever} - get all, get one, categories, counts, statistics</li>
 *   <li>{@link TaskFilterSort} - search, filter and sort</li>
 * </ul>
 * After every successful change the registered {@link TaskChangeListener}s are informed.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskService {

    private final TaskStorage storage;
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final List<TaskChangeListener> listeners = new CopyOnWriteArrayList<>();
    private final TaskSaver saver;
    private final TaskRetriever retriever;
    private final TaskFilterSort filterSort;

    /**
     * Creates the service.
     *
     * @param storage where tasks are stored (the data file or memory)
     */
    public TaskService(TaskStorage storage) {
        this.storage = Objects.requireNonNull(storage, "storage");
        this.saver = new TaskSaver(tasks, storage, this::fire);
        this.retriever = new TaskRetriever(tasks);
        this.filterSort = new TaskFilterSort(tasks);
    }

    // ================================================================ LOAD

    /**
     * Reads all tasks from the storage, replacing what is in memory.
     *
     * @throws StorageException when the storage cannot be read or is corrupt
     */
    public void load() throws StorageException {
        synchronized (tasks) {
            List<Task> loaded = storage.loadAll();
            tasks.clear();
            long next = 1;
            for (Task task : loaded) {
                tasks.put(task.getId(), task);
                next = Math.max(next, task.getId() + 1);
            }
            saver.setNextId(next);
        }
        fire(TaskChangeEvent.Type.LOADED, null);
    }

    // ================================================================ SAVER (add / edit / status / delete)

    /**
     * Adds a task with status Pending.
     *
     * @param title       the title
     * @param description the description, may be null
     * @return a copy of the new task
     * @throws ValidationException when a value is invalid
     * @throws StorageException    when the file cannot be written
     */
    public Task addTask(String title, String description) throws ValidationException, StorageException {
        return addTask(TaskDraft.of(title, description, TaskStatus.PENDING));
    }

    /**
     * Adds a task with a given status.
     *
     * @param title       the title
     * @param description the description, may be null
     * @param status      the status, null means Pending
     * @return a copy of the new task
     * @throws ValidationException when a value is invalid
     * @throws StorageException    when the file cannot be written
     */
    public Task addTask(String title, String description, TaskStatus status)
            throws ValidationException, StorageException {
        return addTask(TaskDraft.of(title, description, status));
    }

    /**
     * Adds a task with all its values (category, due date and time, attachments).
     *
     * @param draft the values
     * @return a copy of the new task
     * @throws ValidationException when a value is invalid
     * @throws StorageException    when the file cannot be written
     */
    public Task addTask(TaskDraft draft) throws ValidationException, StorageException {
        return saver.add(draft);
    }

    /**
     * Changes title and description; everything else stays.
     *
     * @param id          the id of the task
     * @param title       the new title
     * @param description the new description
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws ValidationException   when a value is invalid
     * @throws StorageException      when the file cannot be written
     */
    public Task updateTask(long id, String title, String description)
            throws TaskNotFoundException, ValidationException, StorageException {
        return updateTask(id, title, description, null);
    }

    /**
     * Changes title, description and optionally the status; everything else stays.
     *
     * @param id          the id of the task
     * @param title       the new title
     * @param description the new description
     * @param status      the new status, null keeps the old one
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws ValidationException   when a value is invalid
     * @throws StorageException      when the file cannot be written
     */
    public Task updateTask(long id, String title, String description, TaskStatus status)
            throws TaskNotFoundException, ValidationException, StorageException {
        Task current = getTask(id);
        return updateTask(id, new TaskDraft(title, description, status, current.getCategory(),
                current.getDueDate(), current.getDueTime(), current.getAttachments()));
    }

    /**
     * Edits a task with all its values.
     *
     * @param id    the id of the task
     * @param draft the new values; a null status keeps the old one
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws ValidationException   when a value is invalid
     * @throws StorageException      when the file cannot be written
     */
    public Task updateTask(long id, TaskDraft draft)
            throws TaskNotFoundException, ValidationException, StorageException {
        return saver.update(id, draft);
    }

    /**
     * Changes only the status.
     *
     * @param id     the id of the task
     * @param status the new status
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws StorageException      when the file cannot be written
     */
    public Task changeStatus(long id, TaskStatus status) throws TaskNotFoundException, StorageException {
        return saver.changeStatus(id, status);
    }

    /**
     * Deletes a task.
     *
     * @param id the id of the task
     * @return a copy of the deleted task
     * @throws TaskNotFoundException when no task has this id
     * @throws StorageException      when the file cannot be written
     */
    public Task deleteTask(long id) throws TaskNotFoundException, StorageException {
        return saver.delete(id);
    }

    // ================================================================ RETRIEVER (read only)

    /**
     * Returns all tasks.
     *
     * @return copies of all tasks ordered by id
     */
    public List<Task> getAllTasks() {
        return retriever.getAll();
    }

    /**
     * Returns one task.
     *
     * @param id the id of the task
     * @return a copy of the task
     * @throws TaskNotFoundException when no task has this id
     */
    public Task getTask(long id) throws TaskNotFoundException {
        return retriever.getOne(id);
    }

    /**
     * Returns the ready-made categories followed by the extra ones used by tasks.
     *
     * @return all category names
     */
    public List<String> getCategories() {
        return retriever.getCategories();
    }

    /**
     * Counts the tasks per category.
     *
     * @return category name to number of tasks, without empty categories
     */
    public Map<String, Integer> getCategoryCounts() {
        return retriever.getCategoryCounts();
    }

    /**
     * Counts the tasks per status.
     *
     * @return the totals
     */
    public TaskStatistics getStatistics() {
        return retriever.getStatistics();
    }

    // ================================================================ FILTER / SORT

    /**
     * Searches by text and status.
     *
     * @param query the search text, may be null or blank
     * @param status only tasks with this status, null for all
     * @return the matching tasks, newest first
     */
    public List<Task> search(String query, TaskStatus status) {
        return search(TaskQuery.all().withText(query).withStatus(status));
    }

    /**
     * Filters and sorts with all options.
     *
     * @param query the filters and the sort order
     * @return the matching tasks in the requested order
     */
    public List<Task> search(TaskQuery query) {
        return filterSort.search(query);
    }

    // ================================================================ OBSERVERS

    /**
     * Registers an observer.
     *
     * @param listener the observer
     */
    public void addListener(TaskChangeListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    /**
     * Removes an observer.
     *
     * @param listener the observer to remove
     */
    public void removeListener(TaskChangeListener listener) {
        listeners.remove(listener);
    }

    private void fire(TaskChangeEvent.Type type, Task task) {
        TaskChangeEvent event = new TaskChangeEvent(type, task == null ? null : task.copy());
        for (TaskChangeListener listener : listeners) {
            listener.onTaskChanged(event);
        }
    }

    /**
     * Describes a change of the task collection. Sent to every {@link TaskChangeListener}.
     *
     * @param type what happened
     * @param task a copy of the affected task, null for {@link Type#LOADED}
     * @author Asjid Siddique (30-C)
     */
    public static record TaskChangeEvent(Type type, Task task) {

        /** Kind of change. */
        public enum Type {
            /** Tasks were loaded from storage. */
            LOADED,
            /** A task was added. */
            ADDED,
            /** Title, description or status of a task was changed. */
            UPDATED,
            /** Only the status of a task was changed. */
            STATUS_CHANGED,
            /** A task was deleted. */
            DELETED
        }
    }

    /**
     * Observer of a {@link TaskService}. Implemented by the presenter of the user interface.
     *
     * @author Asjid Siddique (30-C)
     */
    @FunctionalInterface
    public static interface TaskChangeListener {

        /**
         * Called after a change was applied and saved.
         *
         * @param event describes the change
         */
        void onTaskChanged(TaskChangeEvent event);
    }
}
