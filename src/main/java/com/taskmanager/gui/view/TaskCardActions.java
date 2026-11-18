package com.taskmanager.gui.view;

import com.taskmanager.model.Task;
import com.taskmanager.model.TaskModels.TaskStatus;

/**
 * Actions a {@link TaskCard} can request. Implemented by the main view.
 *
 * @author Asjid Siddique (30-C)
 */
public interface TaskCardActions {

    /**
     * The user wants to edit a task.
     *
     * @param task the task
     */
    void onEdit(Task task);

    /**
     * The user wants to delete a task.
     *
     * @param task the task
     */
    void onDelete(Task task);

    /**
     * The user picked a new status.
     *
     * @param task   the task
     * @param status the chosen status
     */
    void onStatusSelected(Task task, TaskStatus status);

    /**
     * Called when the user clicks a screenshot thumbnail of a task.
     *
     * @param task       the task
     * @param attachment the stored file name of the screenshot
     */
    void onPreview(Task task, String attachment);

    /**
     * Returns the image file of a screenshot.
     *
     * @param attachment the stored file name
     * @return the path of the file
     */
    java.nio.file.Path attachmentFile(String attachment);
}
