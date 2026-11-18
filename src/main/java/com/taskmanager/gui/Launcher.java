package com.taskmanager.gui;

import javafx.application.Application;

/**
 * Program entry point.
 * <p>
 * This class deliberately does not extend {@link Application}. Starting the JavaFX
 * application from a plain main class lets the program run from a normal classpath,
 * for example from the IDE, Maven or a fat jar, without extra module options.
 *
 * @author Asjid Siddique (30-C)
 */
public final class Launcher {

    private Launcher() {
    }

    /**
     * Starts the application.
     *
     * @param args command line arguments, not used
     */
    public static void main(String[] args) {
        Application.launch(TaskManagerApp.class, args);
    }
}
