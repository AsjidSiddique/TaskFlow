package com.taskmanager.repository;

import com.taskmanager.exception.TaskExceptions.StorageException;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskStatus;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The data file of the app: reads and writes the tasks as a human-readable text file as {@code key=value} lines.
 * <p>
 * Every task is one block that starts with {@code [task]}:
 * <pre>
 * [task]
 * id=1
 * title=Finish the lab report
 * description=**Chapter 1**\n- intro\n- design
 * status=IN_PROGRESS
 * category=Study
 * due_date=2026-11-20
 * due_time=14:30
 * attachments=shot-1.png;shot-2.png
 * created=2026-11-17T10:15:00
 * updated=2026-11-17T10:20:00
 * </pre>
 * Line breaks inside values are written as {@code \n}. Lines starting with {@code #} are comments.
 * Unknown keys are ignored. If the file does not exist it is created (empty) when it is first loaded.
 *
 * @author Asjid Siddique (30-C)
 */
public class TaskFile implements TaskStorage {

    /** Name of the data file in the project folder. */
    public static final String FILE_NAME = "tasks.txt";

    private static final String HEADER = "# TaskFlow data file (key=value). One [task] block per task.\n"
            + "# You may edit it by hand while the program is closed.";

    private final Path file;

    /**
     * Creates the data file handler.
     *
     * @param file the data file; it and its folder are created when needed
     */
    public TaskFile(Path file) {
        this.file = Objects.requireNonNull(file, "file");
    }

    /**
     * Returns the default location: {@code tasks.txt} in the project folder (the folder that contains
     * {@code pom.xml}, found from the working directory upwards). The system property
     * {@code taskflow.data} overrides it. Outside a project the working directory is used.
     *
     * @return the path of the data file
     */
    public static Path defaultPath() {
        String override = System.getProperty("taskflow.data");
        if (override != null && !override.isBlank()) {
            return Path.of(override).toAbsolutePath();
        }
        Path dir = Path.of(System.getProperty("user.dir", ".")).toAbsolutePath();
        for (Path p = dir; p != null; p = p.getParent()) {
            if (Files.exists(p.resolve("pom.xml"))) {
                return p.resolve(FILE_NAME);
            }
        }
        return dir.resolve(FILE_NAME);
    }

    /**
     * Returns the data file.
     *
     * @return the path of the file
     */
    public Path getFile() {
        return file;
    }

    // ================= READ: fetch the tasks from tasks.txt =================

    @Override
    public List<Task> loadAll() throws StorageException {
        if (!Files.exists(file)) {
            saveAll(new ArrayList<>());
            return new ArrayList<>();
        }
        List<Task> result = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String, String> block = null;
            int blockStart = 0;
            int number = 0;
            String line;
            while ((line = reader.readLine()) != null) {
                number++;
                String text = line.strip();
                if (text.isEmpty() || text.startsWith("#")) {
                    continue;
                }
                if (text.equals("[task]")) {
                    if (block != null) {
                        result.add(toTask(block, blockStart));
                    }
                    block = new LinkedHashMap<>();
                    blockStart = number;
                    continue;
                }
                int eq = text.indexOf('=');
                if (block == null || eq <= 0) {
                    throw new StorageException("Data file is damaged at line " + number + ".");
                }
                block.put(text.substring(0, eq).strip().toLowerCase(), unescape(text.substring(eq + 1)));
            }
            if (block != null) {
                result.add(toTask(block, blockStart));
            }
        } catch (IOException e) {
            throw new StorageException("Could not read " + file + ": " + e.getMessage(), e);
        } catch (StorageException e) {
            backupCorruptFile();
            throw e;
        }
        return result;
    }

    // ================= WRITE: save / update tasks.txt =================

    @Override
    public void saveAll(List<Task> tasks) throws StorageException {
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Task task : tasks) {
                    writer.newLine();
                    writer.write(format(task));
                }
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new StorageException("Could not save tasks to " + file + ": " + e.getMessage(), e);
        }
    }

    /**
     * Writes one task as a block of key=value lines.
     *
     * @param task the task
     * @return the block text, each line ends with a line break
     */
    static String format(Task task) {
        StringBuilder sb = new StringBuilder("[task]\n");
        put(sb, "id", String.valueOf(task.getId()));
        put(sb, "title", escape(task.getTitle()));
        put(sb, "description", escape(task.getDescription()));
        put(sb, "status", task.getStatus().name());
        put(sb, "category", escape(task.getCategory()));
        put(sb, "due_date", task.getDueDate() == null ? "" : task.getDueDate().toString());
        put(sb, "due_time", task.getDueTime() == null ? "" : task.getDueTime().toString());
        put(sb, "attachments", String.join(";", task.getAttachments()));
        put(sb, "created", task.getCreatedAt().toString());
        put(sb, "updated", task.getUpdatedAt().toString());
        return sb.toString();
    }

    private static void put(StringBuilder sb, String key, String value) {
        sb.append(key).append('=').append(value).append('\n');
    }

    private static Task toTask(Map<String, String> v, int line) throws StorageException {
        try {
            String id = require(v, "id", line);
            String title = require(v, "title", line);
            LocalDateTime created = LocalDateTime.parse(require(v, "created", line));
            String updated = v.getOrDefault("updated", "");
            String status = v.getOrDefault("status", "");
            String dueDate = v.getOrDefault("due_date", "");
            String dueTime = v.getOrDefault("due_time", "");
            String attachments = v.getOrDefault("attachments", "");
            return new Task(Long.parseLong(id.strip()), title, v.getOrDefault("description", ""),
                    status.isBlank() ? TaskStatus.PENDING : TaskStatus.valueOf(status.strip()),
                    v.getOrDefault("category", ""),
                    dueDate.isBlank() ? null : LocalDate.parse(dueDate.strip()),
                    dueTime.isBlank() ? null : LocalTime.parse(dueTime.strip()),
                    attachments.isBlank() ? List.of() : Arrays.asList(attachments.split(";")),
                    created, updated.isBlank() ? created : LocalDateTime.parse(updated.strip()));
        } catch (IllegalArgumentException | DateTimeParseException e) {
            throw new StorageException("Data file is damaged in the task starting at line " + line + ".", e);
        }
    }

    private static String require(Map<String, String> v, String key, int line) throws StorageException {
        String value = v.get(key);
        if (value == null || value.isBlank()) {
            throw new StorageException("Data file: the task at line " + line + " has no '" + key + "'.");
        }
        return value;
    }

    static String escape(String text) {
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> sb.append(c);
            }
        }
        return sb.toString();
    }

    static String unescape(String text) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char n = text.charAt(++i);
                switch (n) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    default -> sb.append(n);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private void backupCorruptFile() {
        try {
            Files.copy(file, file.resolveSibling(file.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // the backup is only a courtesy; the original error is reported anyway
        }
    }

    /**
     * Keeps screenshot files in an {@code attachments} folder next to the data file.
     * Tasks only remember the file names.
     *
     * @author Asjid Siddique (30-C)
     */
    public static class AttachmentStore {

        private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss-SSS");

        private final Path folder;

        /**
         * Creates a store.
         *
         * @param folder the folder for the files; created when the first file is saved
         */
        public AttachmentStore(Path folder) {
            this.folder = Objects.requireNonNull(folder, "folder");
        }

        /**
         * Creates the store that belongs to a data file.
         *
         * @param dataFile the task data file
         * @return a store using the {@code attachments} folder beside it
         */
        public static AttachmentStore besides(Path dataFile) {
            Path parent = dataFile.toAbsolutePath().getParent();
            return new AttachmentStore(parent == null ? Path.of("attachments") : parent.resolve("attachments"));
        }

        /**
         * Saves PNG bytes as a new file.
         *
         * @param png the image bytes
         * @return the new file name (without folder)
         * @throws StorageException when the file cannot be written
         */
        public String savePng(byte[] png) throws StorageException {
            try {
                Files.createDirectories(folder);
                String name = "shot-" + LocalDateTime.now().format(STAMP) + ".png";
                Files.write(folder.resolve(name), png);
                return name;
            } catch (IOException e) {
                throw new StorageException("Could not save the screenshot: " + e.getMessage(), e);
            }
        }

        /**
         * Returns the full path of an attachment. Names that try to leave the folder are rejected.
         *
         * @param name the stored file name
         * @return the path inside the attachments folder
         */
        public Path resolve(String name) {
            Path p = folder.resolve(Path.of(name).getFileName().toString());
            return p;
        }

        /**
         * Deletes an attachment file; a missing file is not an error.
         *
         * @param name the stored file name
         */
        public void delete(String name) {
            try {
                Files.deleteIfExists(resolve(name));
            } catch (IOException ignored) {
                // an orphaned screenshot file is harmless
            }
        }
    }
}
