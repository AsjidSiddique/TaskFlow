package com.taskmanager.exception;

/**
 * All exceptions of the application in one place.
 * <p>
 * Each type is a small nested class, so the whole topic can be read in this single file.
 *
 * @author Asjid Siddique (30-C)
 */
public final class TaskExceptions {

    private TaskExceptions() {
    }

    /**
     * Base class of all checked exceptions of the task management system.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class TaskManagerException extends Exception {

        private static final long serialVersionUID = 1L;

        /**
         * Creates an exception with a message.
         *
         * @param message description of the problem
         */
        public TaskManagerException(String message) {
            super(message);
        }

        /**
         * Creates an exception with a message and a cause.
         *
         * @param message description of the problem
         * @param cause   the original exception
         */
        public TaskManagerException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Thrown when tasks cannot be read from or written to the storage.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class StorageException extends TaskManagerException {

        private static final long serialVersionUID = 1L;

        /**
         * Creates a storage exception.
         *
         * @param message description of the problem
         */
        public StorageException(String message) {
            super(message);
        }

        /**
         * Creates a storage exception with a cause.
         *
         * @param message description of the problem
         * @param cause   the original exception
         */
        public StorageException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Thrown when an operation refers to a task id that does not exist.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class TaskNotFoundException extends TaskManagerException {

        private static final long serialVersionUID = 1L;

        /** The id that was not found. */
        private final long taskId;

        /**
         * Creates the exception for a missing task.
         *
         * @param taskId the id that was not found
         */
        public TaskNotFoundException(long taskId) {
            super("Task #" + taskId + " does not exist.");
            this.taskId = taskId;
        }

        /**
         * Returns the id that was not found.
         *
         * @return the missing id
         */
        public long getTaskId() {
            return taskId;
        }
    }

    /**
     * Thrown when user input breaks a rule, for example an empty title.
     * The name of the offending field is available so a user interface can mark it.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class ValidationException extends TaskManagerException {

        private static final long serialVersionUID = 1L;

        /** Name of the invalid field. */
        private final String field;

        /**
         * Creates a validation exception.
         *
         * @param field   name of the invalid field, for example "title"
         * @param message explanation shown to the user
         */
        public ValidationException(String field, String message) {
            super(message);
            
            this.field = field;
            System.out.println(field);
        }

        /**
         * Returns the name of the invalid field.
         *
         * @return the field name
         */
        public String getField() {
            return field;
        }
    }
}
