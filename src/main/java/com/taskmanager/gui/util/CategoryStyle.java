package com.taskmanager.gui.util;

import com.taskmanager.model.TaskModels.Categories;
import javafx.scene.paint.Color;

import java.util.List;
import java.util.Locale;

/**
 * Gives every category its own colour, so chips are easy to tell apart.
 *
 * @author Asjid Siddique (30-C)
 */
public final class CategoryStyle {

    private static final List<Color> PALETTE = List.of(
            Color.web("#8E9AFF"), Color.web("#FF7A90"), Color.web("#4DD6B2"), Color.web("#FFB84D"),
            Color.web("#C77DFF"), Color.web("#5CC8FF"), Color.web("#FF9F6B"), Color.web("#9BE564"),
            Color.web("#FF6FB5"), Color.web("#6FA8FF"), Color.web("#E6C84D"), Color.web("#7DE0E0"));

    private CategoryStyle() {
    }

    /**
     * Returns the colour of a category. Predefined categories always keep the same colour.
     *
     * @param category the category name
     * @return a colour from the palette
     */
    public static Color color(String category) {
        int index = Categories.PREDEFINED.indexOf(Categories.normalize(category));
        if (index < 0) {
            index = Math.floorMod(category.toLowerCase(Locale.ROOT).hashCode(), PALETTE.size());
        }
        return PALETTE.get(index % PALETTE.size());
    }

    /**
     * Returns the colour as a CSS rgba() text with the given opacity.
     *
     * @param color   the colour
     * @param opacity opacity from 0 to 1
     * @return the CSS colour
     */
    public static String rgba(Color color, double opacity) {
        return String.format(Locale.ROOT, "rgba(%d, %d, %d, %.2f)", Math.round(color.getRed() * 255),
                Math.round(color.getGreen() * 255), Math.round(color.getBlue() * 255), opacity);
    }
}
