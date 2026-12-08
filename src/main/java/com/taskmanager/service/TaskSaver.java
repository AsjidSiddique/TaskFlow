package com.taskmanager.service;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.exception.TaskExceptions.TaskNotFoundException;
import com.taskmanager.exception.TaskExceptions.ValidationException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.Categories;
import com.taskmanager.model.TaskModels.TaskDraft;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.repository.TaskStorage;
import com.taskmanager.service.TaskService.TaskChangeEvent;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;

/**
 * SAVER: everything that changes tasks (add, edit, change status, delete).
 * <p>
 * Every change is checked, written to the storage (tasks.txt) and announced to the screens.
 * If writing fails the change is undone, so memory and file never disagree.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskSaver {

    private final Map<Long, Task> tasks;
    private final TaskStorage storage;
    private final BiConsumer<TaskChangeEvent.Type, Task> announce;
    private long nextId = 1;

    /**
     * Creates the saver.
     *
     * @param tasks    the shared task list held by the {@link TaskService}
     * @param storage  where changes are written
     * @param announce called after every successful change
     */
    TaskSaver(Map<Long, Task> tasks, TaskStorage storage, BiConsumer<TaskChangeEvent.Type, Task> announce) {
        this.tasks = tasks;
        this.storage = Objects.requireNonNull(storage, "storage");
        this.announce = announce;
    }

    /**
     * Sets the id the next new task will get (called after loading).
     *
     * @param id the next free id
     */
    void setNextId(long id) {
        this.nextId = id;
    }

    // ---------------------------------------------------------------- ADD

    /**
     * Adds a new task.
     *
     * @param draft the values of the new task
     * @return a copy of the saved task
     * @throws ValidationException when a value is invalid
     * @throws StorageException    when the file cannot be written
     */
    Task add(TaskDraft draft) throws ValidationException, StorageException {
        synchronized (tasks) {
            TaskValidator.validate(draft);
            LocalDateTime now = LocalDateTime.now().withNano(0);
            Task task = new Task(nextId, draft.title().strip(), clean(draft.description()),
                    draft.status() == null ? TaskStatus.PENDING : draft.status(),
                    draft.category(), draft.dueDate(), draft.dueTime(), draft.attachments(), now, now);
            tasks.put(task.getId(), task);
            try {
                write();
            } catch (StorageException e) {
                tasks.remove(task.getId());
                throw e;
            }
            nextId++;
            announce.accept(TaskChangeEvent.Type.ADDED, task);
            return task.copy();
        }
    }

    // ---------------------------------------------------------------- EDIT

    /**
     * Replaces the values of a task (edit).
     *
     * @param id    the id of the task
     * @param draft the new values; a null status keeps the old status
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws ValidationException   when a value is invalid
     * @throws StorageException      when the file cannot be written
     */
    Task update(long id, TaskDraft draft) throws TaskNotFoundException, ValidationException, StorageException {
        synchronized (tasks) {
            Task task = find(id);
            TaskValidator.validate(draft);
            Task backup = task.copy();
            task.setTitle(draft.title().strip());
            task.setDescription(clean(draft.description()));
            task.setCategory(draft.category());
            task.setDueDate(draft.dueDate());
            task.setDueTime(draft.dueTime());
            task.setAttachments(draft.attachments());
            if (draft.status() != null) {
                task.setStatus(draft.status());
            }
            task.setUpdatedAt(LocalDateTime.now().withNano(0));
            try {
                write();
            } catch (StorageException e) {
                tasks.put(id, backup);
                throw e;
            }
            announce.accept(TaskChangeEvent.Type.UPDATED, task);
            return task.copy();
        }
    }

    // ---------------------------------------------------------------- STATUS

    /**
     * Changes only the status (Pending / In Progress / Completed).
     *
     * @param id     the id of the task
     * @param status the new status
     * @return a copy of the saved task
     * @throws TaskNotFoundException when no task has this id
     * @throws StorageException      when the file cannot be written
     */
    Task changeStatus(long id, TaskStatus status) throws TaskNotFoundException, StorageException {
        synchronized (tasks) {
            Task task = find(id);
            Objects.requireNonNull(status, "status");
            Task backup = task.copy();
            task.setStatus(status);
            task.setUpdatedAt(LocalDateTime.now().withNano(0));
            try {
                write();
            } catch (StorageException e) {
                tasks.put(id, backup);
                throw e;
            }
            announce.accept(TaskChangeEvent.Type.STATUS_CHANGED, task);
            return task.copy();
        }
    }

    // ---------------------------------------------------------------- DELETE

    /**
     * Deletes a task.
     *
     * @param id the id of the task
     * @return a copy of the deleted task
     * @throws TaskNotFoundException when no task has this id
     * @throws StorageException      when the file cannot be written
     */
    Task delete(long id) throws TaskNotFoundException, StorageException {
        synchronized (tasks) {
            Task removed = find(id);
            tasks.remove(id);
            try {
                write();
            } catch (StorageException e) {
                tasks.put(id, removed);
                throw e;
            }
            announce.accept(TaskChangeEvent.Type.DELETED, removed);
            return removed.copy();
        }
    }

    // ---------------------------------------------------------------- helpers

    private Task find(long id) throws TaskNotFoundException {
        Task task = tasks.get(id);
        if (task == null) {
            throw new TaskNotFoundException(id);
        }
        return task;
    }

    private void write() throws StorageException {
        storage.saveAll(TaskRetriever.copies(tasks.values()));
    }

    private static String clean(String text) {
        return text == null ? "" : text.strip();
    }

    /**
     * Input rules for tasks. All rules live here so the user interface does not repeat them.
     *
     * @author Asjid Siddique (30-C)
     */
    public static final class TaskValidator {

        /** Maximum number of characters of a title. */
        public static final int MAX_TITLE_LENGTH = 80;

        /** Maximum number of characters of a description. */
        public static final int MAX_DESCRIPTION_LENGTH = 2000;

        private TaskValidator() {
        }

        /**
         * Checks a title and a description.
         *
         * @param title       the title, must not be null, blank or longer than 80 characters;
         *                    a title with only digits is allowed only together with a description
         * @param description the description, may be null but not longer than 2000 characters
         * @throws ValidationException when a rule is broken; the exception names the field
         */
        public static void validate(String title, String description) throws ValidationException {
            if (title == null || title.isBlank()) {
                throw new ValidationException("title", "Title cannot be empty.");
            }
            boolean onlyNumbers = title.strip().matches("\\d+");
            boolean hasDescription = description != null && !description.isBlank();
            if (onlyNumbers && !hasDescription) {
                throw new ValidationException("title",
                        "Title cannot be only numbers. Add letters to the title or add a description.");
            }
            if (title.strip().length() > MAX_TITLE_LENGTH) {
                throw new ValidationException("title",
                        "Title must have at most " + MAX_TITLE_LENGTH + " characters.");
            }
            if (description != null && description.strip().length() > MAX_DESCRIPTION_LENGTH) {
                throw new ValidationException("description",
                        "Description must have at most " + MAX_DESCRIPTION_LENGTH + " characters.");
            }
        }

        /**
         * Checks all values of a draft.
         *
         * @param draft the draft to check
         * @throws ValidationException when a value is invalid
         */
        public static void validate(TaskDraft draft) throws ValidationException {
            validate(draft.title(), draft.description());
            String category = draft.category();
            if (category != null && category.strip().length() > Categories.MAX_LENGTH) {
                throw new ValidationException("category",
                        "Category must have at most " + Categories.MAX_LENGTH + " characters.");
            }
            if (category != null && (category.contains("\n") || category.contains("\r"))) {
                throw new ValidationException("category", "Category must be a single line.");
            }
        }
    }
}