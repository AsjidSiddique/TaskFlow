package com.taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 * Every small model type in one place: statuses, categories, filters, sorting, queries, drafts and statistics.
 * <p>
 * Each type is a small nested class, so the whole topic can be read in this single file.
 *
 * @author Asjid Siddique (30-C)
 */
public final class TaskModels {

    private TaskModels() {
    }

    /**
     * Lifecycle state of a {@link Task}.
     * <p>
     * The three states follow the lab specification: Pending, In Progress and Completed.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum TaskStatus {

        /** Work has not started yet. */
        PENDING("Pending"),

        /** Work is currently being done. */
        IN_PROGRESS("In Progress"),

        /** Work is finished. */
        COMPLETED("Completed");

        private final String label;

        TaskStatus(String label) {
            this.label = label;
        }

        /**
         * Returns the human readable name of this status.
         *
         * @return display label, for example "In Progress"
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns the next status in the cycle Pending, In Progress, Completed, Pending.
         *
         * @return the following status
         */
        public TaskStatus next() {
            TaskStatus[] all = values();
            return all[(ordinal() + 1) % all.length];
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /**
     * The categories that are available from the start. Users can also type their own category name
     * in the task form; it then appears in the lists automatically.
     *
     * @author Asjid Siddique (30-C)
     */
    public static final class Categories {

        /** Category used when none is chosen. */
        public static final String DEFAULT = "General";

        /** Maximum length of a category name. */
        public static final int MAX_LENGTH = 24;

        /** The pre-defined categories, in display order. */
        public static final List<String> PREDEFINED = List.of(
                "General", "Work", "Office", "Personal", "Study", "Home",
                "Shopping", "Health", "Finance", "Travel", "Ideas");

        private Categories() {
        }

        /**
         * Cleans a category name.
         *
         * @param name the raw name, may be null
         * @return the trimmed name, or {@link #DEFAULT} when blank
         */
        public static String normalize(String name) {
            if (name == null || name.isBlank()) {
                return DEFAULT;
            }
            String clean = name.strip().replaceAll("\\s+", " ");
            for (String known : PREDEFINED) {
                if (known.equalsIgnoreCase(clean)) {
                    return known;
                }
            }
            return clean;
        }
    }

    /**
     * Filters tasks by their due date.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum DateFilter {
        /** No filtering. */
        ALL("Any date"),
        /** Due today. */
        TODAY("Today"),
        /** Due tomorrow. */
        TOMORROW("Tomorrow"),
        /** Due in the next seven days, today included. */
        THIS_WEEK("Next 7 days"),
        /** Due moment has passed and the task is not completed. */
        OVERDUE("Overdue"),
        /** No due date set. */
        NO_DATE("No due date");

        private final String label;

        DateFilter(String label) {
            this.label = label;
        }

        /**
         * Returns the text shown to the user.
         *
         * @return the label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Tells whether a task passes this filter.
         *
         * @param task the task to test
         * @param now  the current time
         * @return true when the task matches
         */
        public boolean matches(Task task, LocalDateTime now) {
            LocalDate due = task.getDueDate();
            LocalDate today = now.toLocalDate();
            return switch (this) {
                case ALL -> true;
                case TODAY -> today.equals(due);
                case TOMORROW -> today.plusDays(1).equals(due);
                case THIS_WEEK -> due != null && !due.isBefore(today) && due.isBefore(today.plusDays(7));
                case OVERDUE -> task.isOverdue(now);
                case NO_DATE -> due == null;
            };
        }
    }

    /**
     * Filters tasks by the time of day they are due.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum TimeFilter {
        /** No filtering. */
        ALL("Any time"),
        /** 05:00 to 11:59. */
        MORNING("Morning"),
        /** 12:00 to 16:59. */
        AFTERNOON("Afternoon"),
        /** 17:00 to 20:59. */
        EVENING("Evening"),
        /** 21:00 to 04:59. */
        NIGHT("Night"),
        /** No due time set. */
        NO_TIME("No time");

        private final String label;

        TimeFilter(String label) {
            this.label = label;
        }

        /**
         * Returns the text shown to the user.
         *
         * @return the label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Tells whether a task passes this filter.
         *
         * @param task the task to test
         * @return true when the task matches
         */
        public boolean matches(Task task) {
            LocalTime t = task.getDueTime();
            return switch (this) {
                case ALL -> true;
                case NO_TIME -> t == null;
                case MORNING -> t != null && t.getHour() >= 5 && t.getHour() < 12;
                case AFTERNOON -> t != null && t.getHour() >= 12 && t.getHour() < 17;
                case EVENING -> t != null && t.getHour() >= 17 && t.getHour() < 21;
                case NIGHT -> t != null && (t.getHour() >= 21 || t.getHour() < 5);
            };
        }
    }

    /**
     * Ways to order the task list.
     *
     * @author Asjid Siddique (30-C)
     */
    public static enum TaskSort {
        /** Most recently created first. */
        NEWEST("Newest first"),
        /** Oldest first. */
        OLDEST("Oldest first"),
        /** Earliest due moment first; tasks without a due date come last. */
        DUE("Due date"),
        /** Alphabetical by title. */
        TITLE("Title A-Z");

        private final String label;

        TaskSort(String label) {
            this.label = label;
        }

        /**
         * Returns the text shown to the user.
         *
         * @return the label
         */
        public String getLabel() {
            return label;
        }

        /**
         * Returns the comparator for this order.
         *
         * @return a comparator for tasks
         */
        public Comparator<Task> comparator() {
            Comparator<Task> created = Comparator.comparing(Task::getCreatedAt).thenComparingLong(Task::getId);
            return switch (this) {
                case NEWEST -> created.reversed();
                case OLDEST -> created;
                case DUE -> Comparator.comparing(Task::getDueMoment, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(created.reversed());
                case TITLE -> Comparator.comparing((Task t) -> t.getTitle().toLowerCase()).thenComparing(created);
            };
        }
    }

    /**
     * Everything the user can filter by at the same time.
     *
     * @param text       text that must appear in title, description or category; blank matches all
     * @param status     only this status; null matches all
     * @param category   only this category (ignoring case); null matches all
     * @param dateFilter due-date filter, never null
     * @param timeFilter due-time filter, never null
     * @param sort       the order of the result, never null
     * @author Asjid Siddique (30-C)
     */
    public static record TaskQuery(String text, TaskStatus status, String category,
                            DateFilter dateFilter, TimeFilter timeFilter, TaskSort sort) {

        /** Creates a query; null filters are replaced by "no filtering". */
        public TaskQuery {
            text = text == null ? "" : text.strip();
            dateFilter = dateFilter == null ? DateFilter.ALL : dateFilter;
            timeFilter = timeFilter == null ? TimeFilter.ALL : timeFilter;
            sort = sort == null ? TaskSort.NEWEST : sort;
            category = category == null || category.isBlank() ? null : category.strip();
        }

        /**
         * Returns a query that matches every task, newest first.
         *
         * @return the unfiltered query
         */
        public static TaskQuery all() {
            return new TaskQuery("", null, null, DateFilter.ALL, TimeFilter.ALL, TaskSort.NEWEST);
        }

        /**
         * Tells whether any filter (not the sort order) is active.
         *
         * @return true when at least one filter narrows the result
         */
        public boolean isFiltering() {
            return !text.isEmpty() || status != null || category != null
                    || dateFilter != DateFilter.ALL || timeFilter != TimeFilter.ALL;
        }

        /**
         * Returns a copy with another status.
         *
         * @param value the new status, null for all
         * @return the changed query
         */
        public TaskQuery withStatus(TaskStatus value) {
            return new TaskQuery(text, value, category, dateFilter, timeFilter, sort);
        }

        /**
         * Returns a copy with another search text.
         *
         * @param value the new text
         * @return the changed query
         */
        public TaskQuery withText(String value) {
            return new TaskQuery(value, status, category, dateFilter, timeFilter, sort);
        }

        /**
         * Returns a copy with another category.
         *
         * @param value the new category, null for all
         * @return the changed query
         */
        public TaskQuery withCategory(String value) {
            return new TaskQuery(text, status, value, dateFilter, timeFilter, sort);
        }

        /**
         * Returns a copy with another date filter.
         *
         * @param value the new filter
         * @return the changed query
         */
        public TaskQuery withDateFilter(DateFilter value) {
            return new TaskQuery(text, status, category, value, timeFilter, sort);
        }

        /**
         * Returns a copy with another time filter.
         *
         * @param value the new filter
         * @return the changed query
         */
        public TaskQuery withTimeFilter(TimeFilter value) {
            return new TaskQuery(text, status, category, dateFilter, value, sort);
        }

        /**
         * Returns a copy with another sort order.
         *
         * @param value the new order
         * @return the changed query
         */
        public TaskQuery withSort(TaskSort value) {
            return new TaskQuery(text, status, category, dateFilter, timeFilter, value);
        }
    }

    /**
     * The editable values of a task, as entered in the form.
     *
     * @param title       the title
     * @param description the description, may contain simple markup
     * @param status      the status, null means Pending (new task) or unchanged (update)
     * @param category    the category, blank means {@link Categories#DEFAULT}
     * @param dueDate     the due date or null
     * @param dueTime     the due time or null
     * @param attachments names of attached screenshot files, may be null
     * @author Asjid Siddique (30-C)
     */
    public static record TaskDraft(String title, String description, TaskStatus status, String category,
                            LocalDate dueDate, LocalTime dueTime, List<String> attachments) {

        /**
         * Creates a draft with only title, description and status.
         *
         * @param title       the title
         * @param description the description
         * @param status      the status
         * @return the draft
         */
        public static TaskDraft of(String title, String description, TaskStatus status) {
            return new TaskDraft(title, description, status, Categories.DEFAULT, null, null, List.of());
        }
    }

    /**
     * Immutable summary of how many tasks exist per status.
     *
     * @param total      number of all tasks
     * @param pending    number of pending tasks
     * @param inProgress number of tasks in progress
     * @param completed  number of completed tasks
     * @author Asjid Siddique (30-C)
     */
    public static record TaskStatistics(int total, int pending, int inProgress, int completed) {

        /**
         * Returns statistics for an empty task list.
         *
         * @return all counters zero
         */
        public static TaskStatistics empty() {
            return new TaskStatistics(0, 0, 0, 0);
        }

        /**
         * Returns the number of tasks with the given status.
         *
         * @param status the status to count
         * @return the number of tasks with that status
         */
        public int count(TaskStatus status) {
            return switch (status) {
                case PENDING -> pending;
                case IN_PROGRESS -> inProgress;
                case COMPLETED -> completed;
            };
        }

        /**
         * Returns the share of completed tasks.
         *
         * @return a value between 0.0 and 1.0, zero when there are no tasks
         */
        public double completionRate() {
            return total == 0 ? 0.0 : (double) completed / total;
        }
    }
}
