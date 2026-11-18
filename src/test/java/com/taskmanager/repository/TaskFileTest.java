package com.taskmanager.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskStatus;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import com.taskmanager.repository.TaskFile.AttachmentStore;

/**
 * TaskFileTest.
 * @author Asjid Siddique (30-C)
 */
class TaskFileTest {

    @TempDir
    Path dir;

    @Test
    void missingFileIsCreatedAndGivesEmptyList() throws Exception {
        Path file = dir.resolve("tasks.txt");
        assertTrue(new TaskFile(file).loadAll().isEmpty());
        assertTrue(Files.exists(file), "the data file must be created when it is missing");
    }

    @Test
    void saveAndLoadKeepsEveryFieldIncludingSpecialCharacters() throws Exception {
        TaskFile repo = new TaskFile(dir.resolve("sub/tasks.txt"));
        LocalDateTime now = LocalDateTime.of(2026, 11, 17, 14, 30, 5);
        Task task = new Task(7, "Title=with equals", "**bold**\nline two \\ backslash äö", TaskStatus.IN_PROGRESS,
                "Study", LocalDate.of(2026, 11, 20), LocalTime.of(9, 45), List.of("a.png", "b.png"),
                now, now.plusHours(1));
        Task plain = new Task(8, "Plain", "", TaskStatus.PENDING, now, now);
        repo.saveAll(List.of(task, plain));

        List<Task> loaded = repo.loadAll();
        assertEquals(2, loaded.size());
        Task t = loaded.get(0);
        assertEquals(7, t.getId());
        assertEquals("Title=with equals", t.getTitle());
        assertEquals(task.getDescription(), t.getDescription());
        assertEquals(TaskStatus.IN_PROGRESS, t.getStatus());
        assertEquals("Study", t.getCategory());
        assertEquals(LocalDate.of(2026, 11, 20), t.getDueDate());
        assertEquals(LocalTime.of(9, 45), t.getDueTime());
        assertEquals(List.of("a.png", "b.png"), t.getAttachments());
        assertEquals(now.plusHours(1), t.getUpdatedAt());
        Task p = loaded.get(1);
        assertNull(p.getDueDate());
        assertNull(p.getDueTime());
        assertEquals("General", p.getCategory());
        assertTrue(p.getAttachments().isEmpty());
    }

    @Test
    void handWrittenFileWithOnlyRequiredKeysIsLoaded() throws Exception {
        Path file = dir.resolve("tasks.txt");
        Files.writeString(file, "# comment\n[task]\nid=3\ntitle=Hand made\ncreated=2026-11-17T08:00:00\nfuture_key=ignored\n");
        Task t = new TaskFile(file).loadAll().get(0);
        assertEquals("Hand made", t.getTitle());
        assertEquals(TaskStatus.PENDING, t.getStatus());
    }

    @Test
    void damagedFileThrowsStorageExceptionAndIsBackedUp() throws Exception {
        Path file = dir.resolve("bad.txt");
        Files.writeString(file, "[task]\nid=1\nthis line has no equals sign\n");
        assertThrows(StorageException.class, () -> new TaskFile(file).loadAll());
        assertTrue(Files.exists(dir.resolve("bad.txt.bak")));
    }

    @Test
    void taskWithoutTitleIsReportedAsDamaged() throws Exception {
        Path file = dir.resolve("nt.txt");
        Files.writeString(file, "[task]\nid=1\ncreated=2026-11-17T08:00:00\n");
        assertThrows(StorageException.class, () -> new TaskFile(file).loadAll());
    }

    @Test
    void defaultPathFindsFolderWithPomXml() {
        Path p = TaskFile.defaultPath();
        assertEquals("tasks.txt", p.getFileName().toString());
    }

    @Test
    void attachmentStoreSavesAndDeletesFiles() throws Exception {
        AttachmentStore store = AttachmentStore.besides(dir.resolve("tasks.txt"));
        String name = store.savePng(new byte[] {1, 2, 3});
        assertTrue(Files.exists(store.resolve(name)));
        store.delete(name);
        assertTrue(Files.notExists(store.resolve(name)));
        assertEquals(dir.resolve("attachments"), store.resolve("../../x.png").getParent());
    }
}
