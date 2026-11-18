package com.taskmanager.gui.util;

/**
 * All icons used by the application.
 * <p>
 * Each icon has a resource name. If a PNG with that name exists in {@code /icons} (see
 * {@code download_icons.bat}) it is shown, otherwise the icon is drawn with vector shapes.
 *
 * @author Asjid Siddique (30-C)
 */
public enum IconKind {
    /** Plus sign. */
    ADD("add"),
    /** Pencil. */
    EDIT("edit"),
    /** Trash can. */
    DELETE("trash"),
    /** Check mark. */
    CHECK("check"),
    /** Clock face. */
    CLOCK("clock"),
    /** Magnifying glass. */
    SEARCH("search"),
    /** Information sign. */
    INFO("info"),
    /** Hourglass for pending tasks. */
    PENDING("pending"),
    /** Circular arrow for tasks in progress. */
    PROGRESS("progress"),
    /** Circle with check mark for completed tasks. */
    DONE("done"),
    /** Half-filled circle for the theme switch. */
    THEME("theme"),
    /** Bullet list. */
    LIST("list"),
    /** Warning triangle. */
    WARN("warn"),
    /** Calendar page. */
    CALENDAR("calendar"),
    /** Price tag for categories. */
    TAG("tag"),
    /** Camera for screenshots. */
    CAMERA("camera"),
    /** Funnel for filters. */
    FILTER("filter"),
    /** Cross, always drawn. */
    CLOSE(null);

    private final String resourceName;

    IconKind(String resourceName) {
        this.resourceName = resourceName;
    }

    /**
     * Returns the PNG file name without extension.
     *
     * @return the resource name, or null when the icon is always drawn
     */
    public String getResourceName() {
        return resourceName;
    }
}
