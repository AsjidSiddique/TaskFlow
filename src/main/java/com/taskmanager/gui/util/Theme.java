package com.taskmanager.gui.util;

/**
 * Colour theme of the application. The theme is applied by switching a style class
 * on the root node; the colours themselves are defined in the stylesheet.
 *
 * @author Asjid Siddique (30-C)
 */
public enum Theme {

    /** Dark theme, the default. */
    DARK("theme-dark"),

    /** Light theme. */
    LIGHT("theme-light");

    private final String styleClass;

    Theme(String styleClass) {
        this.styleClass = styleClass;
    }

    /**
     * Returns the CSS style class of this theme.
     *
     * @return the style class
     */
    public String getStyleClass() {
        return styleClass;
    }

    /**
     * Returns the other theme.
     *
     * @return LIGHT for DARK and DARK for LIGHT
     */
    public Theme toggled() {
        return this == DARK ? LIGHT : DARK;
    }

    /**
     * Converts a stored name back to a theme.
     *
     * @param name the enum name, may be null or unknown
     * @return the matching theme, DARK when the name is not valid
     */
    public static Theme fromName(String name) {
        try {
            return name == null ? DARK : valueOf(name);
        } catch (IllegalArgumentException e) {
            return DARK;
        }
    }
}
