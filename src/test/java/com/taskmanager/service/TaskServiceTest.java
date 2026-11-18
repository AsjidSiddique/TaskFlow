package com.taskmanager.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.exception.TaskExceptions.TaskNotFoundException;
import com.taskmanager.exception.TaskExceptions.ValidationException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskStatistics;
import com.taskmanager.model.TaskModels.TaskStatus;
import com.taskmanager.repository.TaskStorage.InMemoryStorage;
import com.taskmanager.repository.TaskStorage;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.taskmanager.service.TaskService.TaskChangeEvent;
import com.taskmanager.service.TaskSaver.TaskValidator;

/**
 * TaskServiceTest.
 * @author Asjid Siddique (30-C)
 */
class TaskServiceTest {

    private TaskService service;
    private final List<TaskChangeEvent> events = new ArrayList<>();

    @BeforeEach
    void setUp() {
        service = new TaskService(new InMemoryStorage());
        service.addListener(events::add);
    }

    @Test
    void addTaskStoresTaskAsPending() throws Exception {
        Task task = service.addTask("Write report", "Chapter 1");
        assertEquals("Write report", task.getTitle());
        assertEquals(TaskStatus.PENDING, task.getStatus());
        assertEquals(1, service.getAllTasks().size());
    }

    @Test
    void emptyTitleIsRejected() {
        ValidationException e = assertThrows(ValidationException.class, () -> service.addTask("   ", "x"));
        assertEquals("title", e.getField());
        assertTrue(service.getAllTasks().isEmpty());
    }

    @Test
    void nullTitleIsRejected() {
        assertThrows(ValidationException.class, () -> service.addTask(null, "x"));
    }

    @Test
    void tooLongTitleAndDescriptionAreRejected() {
        assertThrows(ValidationException.class,
                () -> service.addTask("a".repeat(TaskValidator.MAX_TITLE_LENGTH + 1), ""));
        ValidationException e = assertThrows(ValidationException.class,
                () -> service.addTask("ok", "d".repeat(TaskValidator.MAX_DESCRIPTION_LENGTH + 1)));
        assertEquals("description", e.getField());
    }

    @Test
    void updateChangesTitleDescriptionAndStatus() throws Exception {
        Task task = service.addTask("Old", "old text");
        Task changed = service.updateTask(task.getId(), "New", "new text", TaskStatus.IN_PROGRESS);
        assertEquals("New", changed.getTitle());
        assertEquals("new text", changed.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, changed.getStatus());
    }

    @Test
    void invalidUpdateKeepsOldValues() throws Exception {
        Task task = service.addTask("Keep me", "");
        assertThrows(ValidationException.class, () -> service.updateTask(task.getId(), "", "x"));
        assertEquals("Keep me", service.getTask(task.getId()).getTitle());
    }

    @Test
    void changeStatusWorksForAllThreeStatuses() throws Exception {
        Task task = service.addTask("Task", "");
        for (TaskStatus status : TaskStatus.values()) {
            assertEquals(status, service.changeStatus(task.getId(), status).getStatus());
        }
    }

    @Test
    void deleteRemovesTask() throws Exception {
        Task task = service.addTask("Delete me", "");
        service.deleteTask(task.getId());
        assertTrue(service.getAllTasks().isEmpty());
        assertThrows(TaskNotFoundException.class, () -> service.getTask(task.getId()));
    }

    @Test
    void unknownIdThrowsTaskNotFound() {
        assertThrows(TaskNotFoundException.class, () -> service.deleteTask(99));
        assertThrows(TaskNotFoundException.class, () -> service.changeStatus(99, TaskStatus.COMPLETED));
        assertThrows(TaskNotFoundException.class, () -> service.updateTask(99, "a", "b"));
    }

    @Test
    void returnedTasksAreCopies() throws Exception {
        Task task = service.addTask("Original", "");
        task.setTitle("Hacked");
        assertEquals("Original", service.getTask(task.getId()).getTitle());
    }

    @Test
    void searchFiltersByTextAndStatus() throws Exception {
        service.addTask("Buy milk", "from the shop", TaskStatus.PENDING);
        service.addTask("Write code", "java project", TaskStatus.IN_PROGRESS);
        service.addTask("Read book", "JAVA concepts", TaskStatus.COMPLETED);
        assertEquals(2, service.search("java", null).size());
        assertEquals(1, service.search("java", TaskStatus.COMPLETED).size());
        assertEquals(3, service.search("  ", null).size());
        assertTrue(service.search("zzz", null).isEmpty());
    }

    @Test
    void statisticsCountPerStatus() throws Exception {
        service.addTask("a", "", TaskStatus.PENDING);
        service.addTask("b", "", TaskStatus.IN_PROGRESS);
        service.addTask("c", "", TaskStatus.COMPLETED);
        service.addTask("d", "", TaskStatus.COMPLETED);
        TaskStatistics stats = service.getStatistics();
        assertEquals(4, stats.total());
        assertEquals(1, stats.pending());
        assertEquals(1, stats.inProgress());
        assertEquals(2, stats.completed());
        assertEquals(0.5, stats.completionRate(), 0.0001);
    }

    @Test
    void listenersReceiveEventsInOrder() throws Exception {
        Task task = service.addTask("Event", "");
        service.changeStatus(task.getId(), TaskStatus.COMPLETED);
        service.updateTask(task.getId(), "Event 2", "");
        service.deleteTask(task.getId());
        assertEquals(List.of(TaskChangeEvent.Type.ADDED, TaskChangeEvent.Type.STATUS_CHANGED,
                TaskChangeEvent.Type.UPDATED, TaskChangeEvent.Type.DELETED),
                events.stream().map(TaskChangeEvent::type).toList());
    }

    @Test
    void failedSaveRollsBackAndSendsNoEvent() {
        TaskService failing = new TaskService(new TaskStorage() {
            @Override
            public List<Task> loadAll() {
                return new ArrayList<>();
            }

            @Override
            public void saveAll(List<Task> tasks) throws StorageException {
                throw new StorageException("disk full");
            }
        });
        List<TaskChangeEvent> seen = new ArrayList<>();
        failing.addListener(seen::add);
        assertThrows(StorageException.class, () -> failing.addTask("Lost", ""));
        assertTrue(failing.getAllTasks().isEmpty());
        assertTrue(seen.isEmpty());
    }

    @Test
    void idsKeepGrowingAfterDelete() throws Exception {
        Task first = service.addTask("one", "");
        service.deleteTask(first.getId());
        Task second = service.addTask("two", "");
        assertFalse(first.getId() == second.getId());
    }
}
