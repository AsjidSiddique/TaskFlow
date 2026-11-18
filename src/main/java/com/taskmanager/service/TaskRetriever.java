package com.taskmanager.service;

import com.taskmanager.exception.TaskExceptions.TaskNotFoundException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.Categories;
import com.taskmanager.model.TaskModels.TaskStatistics;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * RETRIEVER: everything that only reads tasks (get all, get one, categories, counts, statistics).
 * Nothing here changes a task.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskRetriever {

    private final Map<Long, Task> tasks;

    /**
     * Creates the retriever.
     *
     * @param tasks the shared task list held by the {@link TaskService}
     */
    TaskRetriever(Map<Long, Task> tasks) {
        this.tasks = tasks;
    }

    /**
     * Returns all tasks.
     *
     * @return copies of all tasks ordered by id
     */
    List<Task> getAll() {
        synchronized (tasks) {
            return copies(tasks.values());
        }
    }

    /**
     * Returns one task.
     *
     * @param id the id of the task
     * @return a copy of the task
     * @throws TaskNotFoundException when no task has this id
     */
    Task getOne(long id) throws TaskNotFoundException {
        synchronized (tasks) {
            Task task = tasks.get(id);
            if (task == null) {
                throw new TaskNotFoundException(id);
            }
            return task.copy();
        }
    }

    /**
     * Returns the ready-made categories followed by the extra ones used by tasks.
     *
     * @return all category names
     */
    List<String> getCategories() {
        synchronized (tasks) {
            List<String> names = new ArrayList<>(Categories.PREDEFINED);
            List<String> extra = new ArrayList<>();
            for (Task task : tasks.values()) {
                String c = task.getCategory();
                if (names.stream().noneMatch(n -> n.equalsIgnoreCase(c))
                        && extra.stream().noneMatch(n -> n.equalsIgnoreCase(c))) {
                    extra.add(c);
                }
            }
            extra.sort(String.CASE_INSENSITIVE_ORDER);
            names.addAll(extra);
            return names;
        }
    }

    /**
     * Counts the tasks per category (categories without tasks are left out).
     *
     * @return category name to number of tasks
     */
    Map<String, Integer> getCategoryCounts() {
        synchronized (tasks) {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (String name : getCategories()) {
                int n = 0;
                for (Task task : tasks.values()) {
                    if (task.getCategory().equalsIgnoreCase(name)) {
                        n++;
                    }
                }
                if (n > 0) {
                    counts.put(name, n);
                }
            }
            return counts;
        }
    }

    /**
     * Counts the tasks per status.
     *
     * @return the totals
     */
    TaskStatistics getStatistics() {
        synchronized (tasks) {
            int pending = 0;
            int inProgress = 0;
            int completed = 0;
            for (Task task : tasks.values()) {
                switch (task.getStatus()) {
                    case PENDING -> pending++;
                    case IN_PROGRESS -> inProgress++;
                    case COMPLETED -> completed++;
                }
            }
            return new TaskStatistics(tasks.size(), pending, inProgress, completed);
        }
    }

    /**
     * Makes independent copies of tasks so callers can never change the stored ones.
     *
     * @param source the tasks
     * @return a new list of copies
     */
    static List<Task> copies(Iterable<Task> source) {
        List<Task> out = new ArrayList<>();
        for (Task task : source) {
            out.add(task.copy());
        }
        return out;
    }
}
