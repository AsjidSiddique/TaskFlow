package com.taskmanager.service;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskQuery;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * FILTER / SORT: finds the tasks that match a {@link TaskQuery} and puts them in order.
 * <p>
 * A task must pass every filter that is set: status, category, due date, due time and search text
 * (searched in title, description and category). The result is then sorted by the chosen order.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskFilterSort {

    private final Map<Long, Task> tasks;

    /**
     * Creates the filter.
     *
     * @param tasks the shared task list held by the {@link TaskService}
     */
    TaskFilterSort(Map<Long, Task> tasks) {
        this.tasks = tasks;
    }

    /**
     * Filters and sorts the tasks.
     *
     * @param query the filters and the sort order
     * @return copies of the matching tasks in the requested order
     */
    List<Task> search(TaskQuery query) {
        synchronized (tasks) {
            String text = query.text().toLowerCase(Locale.ROOT);
            LocalDateTime now = LocalDateTime.now();
            List<Task> result = new ArrayList<>();
            for (Task task : tasks.values()) {
                // 1. filter by status
                if (query.status() != null && task.getStatus() != query.status()) {
                    continue;
                }
                // 2. filter by category
                if (query.category() != null && !task.getCategory().equalsIgnoreCase(query.category())) {
                    continue;
                }
                // 3. filter by due date and due time
                if (!query.dateFilter().matches(task, now) || !query.timeFilter().matches(task)) {
                    continue;
                }
                // 4. filter by search text
                if (!text.isEmpty()
                        && !task.getTitle().toLowerCase(Locale.ROOT).contains(text)
                        && !task.getDescription().toLowerCase(Locale.ROOT).contains(text)
                        && !task.getCategory().toLowerCase(Locale.ROOT).contains(text)) {
                    continue;
                }
                result.add(task.copy());
            }
            // 5. sort
            result.sort(query.sort().comparator());
            return result;
        }
    }
}
