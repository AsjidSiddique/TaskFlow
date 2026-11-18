package com.taskmanager.gui.util;

import com.taskmanager.model.TaskModels.TaskStatus;
import javafx.scene.paint.Color;

/**
 * Maps a {@link TaskStatus} to its colour and icon. Presentation details like these
 * belong to the GUI module, not to the core model.
 *
 * @author Asjid Siddique (30-C)
 */
public final class StatusStyle {

    private StatusStyle() {
    }

    /**
     * Returns the colour of a status.
     *
     * @param status the status
     * @return amber for pending, blue for in progress, green for completed
     */
    public static Color color(TaskStatus status) {
        return switch (status) {
            case PENDING -> Color.web("#F5A524");
            case IN_PROGRESS -> Color.web("#4F8CFF");
            case COMPLETED -> Color.web("#2DD4A0");
        };
    }

    /**
     * Returns the icon of a status.
     *
     * @param status the status
     * @return the icon kind
     */
    public static IconKind icon(TaskStatus status) {
        return switch (status) {
            case PENDING -> IconKind.PENDING;
            case IN_PROGRESS -> IconKind.PROGRESS;
            case COMPLETED -> IconKind.DONE;
        };
    }
}
