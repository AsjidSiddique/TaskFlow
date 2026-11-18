package com.taskmanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taskmanager.exception.TaskExceptions.ValidationException;
import com.taskmanager.model.TaskModels.DateFilter;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskDraft;
import com.taskmanager.model.TaskModels.TaskQuery;
import com.taskmanager.model.TaskModels.TaskSort;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.model.TaskModels.TimeFilter;
import com.taskmanager.repository.TaskStorage.InMemoryStorage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * TaskQueryTest.
 * @author Asjid Siddique (30-C)
 */
class TaskQueryTest {

    private TaskService service;
    private final LocalDate today = LocalDate.now();

    @BeforeEach
    void setUp() throws Exception {
        service = new TaskService(new InMemoryStorage());
        add("Morning run", "Health", today, LocalTime.of(7, 0), TaskStatus.PENDING);
        add("Team meeting", "Work", today, LocalTime.of(14, 30), TaskStatus.IN_PROGRESS);
        add("Buy milk", "Shopping", today.plusDays(1), LocalTime.of(18, 0), TaskStatus.PENDING);
        add("Old report", "Work", today.minusDays(3), null, TaskStatus.PENDING);
        add("Filed taxes", "Finance", today.minusDays(5), null, TaskStatus.COMPLETED);
        add("Someday idea", "Ideas", null, null, TaskStatus.PENDING);
    }

    private void add(String title, String category, LocalDate date, LocalTime time, TaskStatus status)
            throws Exception {
        service.addTask(new TaskDraft(title, "", status, category, date, time, List.of()));
    }

    private List<String> titles(TaskQuery q) {
        return service.search(q).stream().map(Task::getTitle).toList();
    }

    @Test
    void categoryFilterIgnoresCase() {
        assertEquals(2, titles(TaskQuery.all().withCategory("work")).size());
    }

    @Test
    void dateFilters() {
        assertEquals(2, titles(TaskQuery.all().withDateFilter(DateFilter.TODAY)).size());
        assertEquals(List.of("Buy milk"), titles(TaskQuery.all().withDateFilter(DateFilter.TOMORROW)));
        assertEquals(List.of("Someday idea"), titles(TaskQuery.all().withDateFilter(DateFilter.NO_DATE)));
        assertEquals(3, titles(TaskQuery.all().withDateFilter(DateFilter.THIS_WEEK)).size(),
                "today x2 + tomorrow are inside the next 7 days");
    }

    @Test
    void overdueIgnoresCompletedTasks() {
        List<String> overdue = titles(TaskQuery.all().withDateFilter(DateFilter.OVERDUE));
        assertTrue(overdue.contains("Old report"));
        assertTrue(!overdue.contains("Filed taxes"), "completed tasks are never overdue");
        assertTrue(!overdue.contains("Buy milk"));
    }

    @Test
    void timeFilters() {
        assertEquals(List.of("Morning run"), titles(TaskQuery.all().withTimeFilter(TimeFilter.MORNING)));
        assertEquals(List.of("Team meeting"), titles(TaskQuery.all().withTimeFilter(TimeFilter.AFTERNOON)));
        assertEquals(List.of("Buy milk"), titles(TaskQuery.all().withTimeFilter(TimeFilter.EVENING)));
        assertEquals(3, titles(TaskQuery.all().withTimeFilter(TimeFilter.NO_TIME)).size());
    }

    @Test
    void filtersCombineWithStatusAndText() {
        TaskQuery q = TaskQuery.all().withStatus(TaskStatus.PENDING).withCategory("Work").withText("report");
        assertEquals(List.of("Old report"), titles(q));
        assertTrue(q.isFiltering());
        assertTrue(!TaskQuery.all().isFiltering());
    }

    @Test
    void textSearchAlsoFindsCategoryNames() {
        assertEquals(List.of("Buy milk"), titles(TaskQuery.all().withText("shopping")));
    }

    @Test
    void sortByDueDateAndTitle() {
        List<String> due = titles(TaskQuery.all().withSort(TaskSort.DUE));
        assertEquals("Filed taxes", due.get(0));
        assertEquals("Someday idea", due.get(due.size() - 1));
        assertEquals("Buy milk", titles(TaskQuery.all().withSort(TaskSort.TITLE)).get(0));
    }

    @Test
    void categoriesContainPredefinedAndCustomOnes() throws Exception {
        service.addTask(new TaskDraft("x", "", null, "  My   Hobby ", null, null, null));
        List<String> names = service.getCategories();
        assertTrue(names.contains("Office"));
        assertTrue(names.contains("My Hobby"));
        assertEquals(1, service.getCategoryCounts().get("My Hobby"));
    }

    @Test
    void blankCategoryBecomesGeneralAndLongCategoryIsRejected() throws Exception {
        assertEquals("General", service.addTask(new TaskDraft("y", "", null, "  ", null, null, null)).getCategory());
        org.junit.jupiter.api.Assertions.assertThrows(ValidationException.class,
                () -> service.addTask(new TaskDraft("z", "", null, "c".repeat(40), null, null, null)));
    }

    @Test
    void updateChangesCategoryDateAndAttachments() throws Exception {
        Task t = service.addTask("Move me", "");
        Task u = service.updateTask(t.getId(), new TaskDraft("Moved", "d", TaskStatus.COMPLETED, "Travel",
                today, LocalTime.NOON, List.of("s.png")));
        assertEquals("Travel", u.getCategory());
        assertEquals(LocalTime.NOON, u.getDueTime());
        assertEquals(List.of("s.png"), u.getAttachments());
        assertEquals(TaskStatus.COMPLETED, u.getStatus());
    }
}
