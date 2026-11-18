package com.taskmanager;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * Guards the layering: model/service/repository/exception must never depend on JavaFX or the gui package.
 *
 * @author Asjid Siddique (30-C)
 */
class ArchitectureTest {

    private static final List<String> CORE = List.of("model", "service", "repository", "exception");

    @Test
    void corePackagesDoNotDependOnGui() throws IOException {
        Path root = Path.of("src", "main", "java", "com", "taskmanager");
        for (String pkg : CORE) {
            try (Stream<Path> files = Files.walk(root.resolve(pkg))) {
                for (Path f : files.filter(p -> p.toString().endsWith(".java")).toList()) {
                    String src = Files.readString(f);
                    assertTrue(!src.contains("import javafx.") && !src.contains("com.taskmanager.gui"),
                            f + " must not depend on JavaFX or the gui package");
                }
            }
        }
    }
}
