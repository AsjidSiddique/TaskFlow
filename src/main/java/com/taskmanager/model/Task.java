package com.taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.model.TaskModels.Categories;

/**
 * A single task of the task management system.
 * <p>
 * A task has an id, a title, a description and a {@link TaskStatus}. The creation and last
 * modification time are tracked automatically by the service layer. Two tasks are equal
 * when they have the same id.
 *
 * @author Asjid Siddique (30-C)
 */
public final class Task {

    private final long id;
    private String title;
    private String description;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String category = Categories.DEFAULT;
    private LocalDate dueDate;
    private LocalTime dueTime;
    private final List<String> attachments = new ArrayList<>();

    /**
     * Creates a task.
     *
     * @param id          unique identifier
     * @param title       short title, must not be null
     * @param description longer text, null is treated as empty
     * @param status      current status, must not be null
     * @param createdAt   creation time, must not be null
     * @param updatedAt   last modification time, null means the creation time
     */
    public Task(long id, String title, String description, TaskStatus status,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = Objects.requireNonNull(title, "title");
        this.description = description == null ? "" : description;
        this.status = Objects.requireNonNull(status, "status");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
        this.updatedAt = updatedAt == null ? createdAt : updatedAt;
    }

    /**
     * Creates a task with all fields.
     *
     * @param id          unique identifier
     * @param title       short title, must not be null
     * @param description longer text (may contain simple markup), null is treated as empty
     * @param status      current status, must not be null
     * @param category    category name, blank means {@link Categories#DEFAULT}
     * @param dueDate     due date, may be null
     * @param dueTime     due time, may be null (a time without a date is allowed)
     * @param attachments file names of attached screenshots, may be null
     * @param createdAt   creation time, must not be null
     * @param updatedAt   last modification time, null means the creation time
     */
    public Task(long id, String title, String description, TaskStatus status, String category,
                LocalDate dueDate, LocalTime dueTime, List<String> attachments,
                LocalDateTime createdAt, LocalDateTime updatedAt) {
        this(id, title, description, status, createdAt, updatedAt);
        setCategory(category);
        this.dueDate = dueDate;
        this.dueTime = dueTime;
        setAttachments(attachments);
    }

    /**
     * Returns the unique id.
     *
     * @return the id
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Changes the title.
     *
     * @param title the new title, must not be null
     */
    public void setTitle(String title) {
        this.title = Objects.requireNonNull(title, "title");
    }

    /**
     * Returns the description.
     *
     * @return the description, never null
     */
    public String getDescription() {
        return description;
    }

    /**
     * Changes the description.
     *
     * @param description the new description, null is treated as empty
     */
    public void setDescription(String description) {
        this.description = description == null ? "" : description;
    }

    /**
     * Returns the status.
     *
     * @return the status
     */
    public TaskStatus getStatus() {
        return status;
    }

    /**
     * Changes the status.
     *
     * @param status the new status, must not be null
     */
    public void setStatus(TaskStatus status) {
        this.status = Objects.requireNonNull(status, "status");
    }

    /**
     * Returns the category.
     *
     * @return the category name, never blank
     */
    public String getCategory() {
        return category;
    }

    /**
     * Changes the category.
     *
     * @param category the new category, blank means {@link Categories#DEFAULT}
     */
    public void setCategory(String category) {
        this.category = Categories.normalize(category);
    }

    /**
     * Returns the due date.
     *
     * @return the due date or null
     */
    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Changes the due date.
     *
     * @param dueDate the new due date, null removes it
     */
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    /**
     * Returns the due time.
     *
     * @return the due time or null
     */
    public LocalTime getDueTime() {
        return dueTime;
    }

    /**
     * Changes the due time.
     *
     * @param dueTime the new due time, null removes it
     */
    public void setDueTime(LocalTime dueTime) {
        this.dueTime = dueTime;
    }

    /**
     * Returns the point in time when the task is due. A date without a time means the end of that day.
     *
     * @return the due moment or null when the task has no due date
     */
    public LocalDateTime getDueMoment() {
        if (dueDate == null) {
            return null;
        }
        return dueTime == null ? dueDate.atTime(23, 59, 59) : dueDate.atTime(dueTime);
    }

    /**
     * Tells whether the task is not completed and its due moment has passed.
     *
     * @param now the current time
     * @return true when the task is overdue
     */
    public boolean isOverdue(LocalDateTime now) {
        LocalDateTime due = getDueMoment();
        return due != null && status != TaskStatus.COMPLETED && due.isBefore(now);
    }

    /**
     * Returns the attached screenshot file names.
     *
     * @return an unmodifiable list, never null
     */
    public List<String> getAttachments() {
        return List.copyOf(attachments);
    }

    /**
     * Replaces the attached screenshot file names.
     *
     * @param names the new names, null means none
     */
    public void setAttachments(List<String> names) {
        attachments.clear();
        if (names != null) {
            for (String name : names) {
                if (name != null && !name.isBlank()) {
                    attachments.add(name);
                }
            }
        }
    }

    /**
     * Returns the creation time.
     *
     * @return the creation time
     */
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Returns the time of the last modification.
     *
     * @return the last modification time
     */
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    /**
     * Sets the time of the last modification.
     *
     * @param updatedAt the new time, must not be null
     */
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /**
     * Tells whether the task was changed after it was created.
     *
     * @return true when the last modification is later than the creation
     */
    public boolean isEdited() {
        return updatedAt.isAfter(createdAt.plusSeconds(1));
    }

    /**
     * Creates an independent copy. The service hands out copies so that callers can
     * never change the stored task by accident.
     *
     * @return a new task with the same values
     */
    public Task copy() {
        return new Task(id, title, description, status, category, dueDate, dueTime,
                attachments, createdAt, updatedAt);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Task other && other.id == id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public String toString() {
        return "Task[" + id + ", " + title + ", " + status + "]";
    }
}
