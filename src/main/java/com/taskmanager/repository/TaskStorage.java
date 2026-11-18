package com.taskmanager.repository;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.model.Task;
import java.util.ArrayList;
import java.util.List;

/**
 * Where tasks are kept (file or memory). The service does not care whether this is a file, a database or memory.
 *
 * @author Asjid Siddique (30-C)
 */
public interface TaskStorage {

    /**
     * Reads all stored tasks.
     *
     * @return the stored tasks, empty when nothing is stored yet
     * @throws StorageException when the storage cannot be read or is corrupt
     */
    List<Task> loadAll() throws StorageException;

    /**
     * Replaces the stored tasks.
     *
     * @param tasks the complete list of tasks to store
     * @throws StorageException when the storage cannot be written
     */
    void saveAll(List<Task> tasks) throws StorageException;

    /**
     * Storage that keeps tasks only in memory. Used for tests and demonstrations.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class InMemoryStorage implements TaskStorage {

        private List<Task> stored = new ArrayList<>();

        /** Creates an empty storage. */
        public InMemoryStorage() {
        }

        @Override
        public List<Task> loadAll() {
            return copy(stored);
        }

        @Override
        public void saveAll(List<Task> tasks) {
            stored = copy(tasks);
        }

        private static List<Task> copy(List<Task> source) {
            List<Task> out = new ArrayList<>();
            for (Task task : source) {
                out.add(task.copy());
            }
            return out;
        }
    }
}
