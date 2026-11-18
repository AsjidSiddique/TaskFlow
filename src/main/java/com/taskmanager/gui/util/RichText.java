package com.taskmanager.gui.util;

import javafx.scene.control.TextArea;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/**
 * Simple note markup, like the formatting buttons of the Windows Sticky Notes:
 * <ul>
 *   <li>{@code **bold**}</li>
 *   <li>{@code ^^italic^^}</li>
 *   <li>{@code __underline__}</li>
 *   <li>{@code ~~strikethrough~~}</li>
 *   <li>lines starting with {@code "- "} or {@code "• "} are bullet points</li>
 * </ul>
 * The markup is stored as plain text in the task description. This class turns it into styled
 * JavaFX text and offers the editing helpers used by the toolbar.
 *
 * @author Asjid Siddique (30-C)
 */
public final class RichText {

    /** Marker for bold text. */
    public static final String BOLD = "**";
    /** Marker for italic text. */
    public static final String ITALIC = "^^";
    /** Marker for underlined text. */
    public static final String UNDERLINE = "__";
    /** Marker for struck-through text. */
    public static final String STRIKE = "~~";
    /** Prefix of a bullet line. */
    public static final String BULLET = "\u2022 ";

    private static final String[] MARKERS = {BOLD, UNDERLINE, STRIKE, ITALIC};
    /** Legacy single-star italic written by older versions; shown as italic and never as raw stars. */
    private static final String LEGACY_ITALIC = "*";

    private RichText() {
    }

    /**
     * Builds styled text from markup.
     *
     * @param markup     the description text, may be null
     * @param styleClass CSS class given to every text piece (controls the colour)
     * @param fontSize   font size in pixels
     * @return a text flow that wraps to the width of its parent
     */
    public static TextFlow render(String markup, String styleClass, double fontSize) {
        TextFlow flow = new TextFlow();
        String[] lines = (markup == null ? "" : markup).split("\n", -1);
        for (int n = 0; n < lines.length; n++) {
            String line = lines[n].replace("\r", "");
            if (line.startsWith("- ")) {
                line = BULLET + line.substring(2);
            }
            renderLine(flow, line, styleClass, fontSize);
            if (n < lines.length - 1) {
                flow.getChildren().add(piece("\n", styleClass, fontSize, false, false, false, false));
            }
        }
        return flow;
    }

    private static void renderLine(TextFlow flow, String line, String styleClass, double size) {
        boolean bold = false;
        boolean italic = false;
        boolean underline = false;
        boolean strike = false;
        StringBuilder buffer = new StringBuilder();
        int i = 0;
        while (i < line.length()) {
            String marker = markerAt(line, i);
            if (marker != null) {
                if (buffer.length() > 0) {
                    flow.getChildren().add(piece(buffer.toString(), styleClass, size, bold, italic, underline, strike));
                    buffer.setLength(0);
                }
                switch (marker) {
                    case BOLD -> bold = !bold;
                    case ITALIC -> italic = !italic;
                    case UNDERLINE -> underline = !underline;
                    default -> strike = !strike;
                }
                i += marker.length();
            } else if (line.startsWith(LEGACY_ITALIC, i)) {
                i++; // stray star from old data: never shown
            } else {
                buffer.append(line.charAt(i));
                i++;
            }
        }
        if (buffer.length() > 0) {
            flow.getChildren().add(piece(buffer.toString(), styleClass, size, bold, italic, underline, strike));
        }
    }

    private static String markerAt(String line, int i) {
        for (String marker : MARKERS) {
            if (line.startsWith(marker, i)) {
                return marker;
            }
        }
        return null;
    }

    private static Text piece(String text, String styleClass, double size,
                              boolean bold, boolean italic, boolean underline, boolean strike) {
        Text t = new Text(text);
        t.getStyleClass().add(styleClass);
        t.setStyle("-fx-font-size: " + size + "px;"
                + (bold ? "-fx-font-weight: bold;" : "")
                + (italic ? "-fx-font-style: italic;" : ""));
        t.setUnderline(underline);
        t.setStrikethrough(strike);
        return t;
    }

    /**
     * Removes all markup.
     *
     * @param markup the description text
     * @return the readable text without markers
     */
    public static String toPlain(String markup) {
        if (markup == null) {
            return "";
        }
        return markup.replace(BOLD, "").replace(UNDERLINE, "").replace(STRIKE, "")
                .replace(ITALIC, "").replace(LEGACY_ITALIC, "").replace("\n- ", "\n" + BULLET);
    }

    /**
     * Wraps the selected text in a marker, or removes the marker when the selection already has it.
     * Without a selection an empty pair is inserted and the caret is put between the markers.
     *
     * @param area   the text area
     * @param marker one of the marker constants
     */
    public static void toggleMarker(TextArea area, String marker) {
        int start = area.getSelection().getStart();
        int end = area.getSelection().getEnd();
        String text = area.getText();
        int len = marker.length();
        if (start == end) {
            area.insertText(start, marker + marker);
            area.positionCaret(start + len);
            return;
        }
        String selected = text.substring(start, end);
        boolean wrappedInside = selected.length() >= 2 * len && selected.startsWith(marker) && selected.endsWith(marker);
        boolean wrappedOutside = start >= len && text.startsWith(marker, start - len)
                && text.startsWith(marker, end);
        if (wrappedInside) {
            area.replaceText(start, end, selected.substring(len, selected.length() - len));
            area.selectRange(start, end - 2 * len);
        } else if (wrappedOutside) {
            area.replaceText(start - len, end + len, selected);
            area.selectRange(start - len, end - len);
        } else {
            area.replaceText(start, end, marker + selected + marker);
            area.selectRange(start + len, end + len);
        }
        area.requestFocus();
    }

    /**
     * Adds or removes the bullet prefix on every line touched by the selection.
     *
     * @param area the text area
     */
    public static void toggleBullets(TextArea area) {
        String text = area.getText();
        int selStart = area.getSelection().getStart();
        int selEnd = area.getSelection().getEnd();
        int from = text.lastIndexOf('\n', Math.max(0, selStart) - 1) + 1;
        int to = text.indexOf('\n', selEnd);
        if (to < 0) {
            to = text.length();
        }
        String[] lines = text.substring(from, to).split("\n", -1);
        boolean allBullets = true;
        for (String line : lines) {
            if (!line.startsWith(BULLET) && !line.startsWith("- ")) {
                allBullets = false;
            }
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (allBullets) {
                line = line.startsWith(BULLET) ? line.substring(BULLET.length()) : line.substring(2);
            } else if (!line.startsWith(BULLET) && !line.startsWith("- ")) {
                line = BULLET + line;
            }
            out.append(line);
            if (i < lines.length - 1) {
                out.append('\n');
            }
        }
        area.replaceText(from, to, out.toString());
        area.selectRange(from, from + out.length());
        area.requestFocus();
    }
}
