package com.taskmanager.gui.util;

import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.net.URL;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Factory for icons. Uses PNG files from {@code /icons} when available (downloaded by
 * {@code download_icons.bat}) and falls back to icons drawn with vector shapes.
 * Drawn icons follow the theme through the CSS classes {@code icon-stroke} and
 * {@code icon-fill} unless an explicit colour is given.
 *
 * @author Asjid Siddique (30-C)
 */
public final class Icons {

    private static final Map<IconKind, Image> CACHE = new EnumMap<>(IconKind.class);
    private static final Set<IconKind> MISSING = EnumSet.noneOf(IconKind.class);

    private Icons() {
    }

    /**
     * Creates an icon, preferring the PNG file.
     *
     * @param kind which icon
     * @param size width and height in pixels
     * @param tint colour for the drawn version, null follows the theme; ignored for PNG icons
     * @return the icon node, never receives mouse events
     */
    public static Node create(IconKind kind, double size, Color tint) {
        Image image = load(kind);
        if (image != null) {
            ImageView view = new ImageView(image);
            view.setFitWidth(size);
            view.setFitHeight(size);
            view.setPreserveRatio(true);
            view.setSmooth(true);
            return frame(size, view);
        }
        return vector(kind, size, tint);
    }

    /**
     * Creates an icon that is always drawn with vector shapes, even if a PNG exists.
     *
     * @param kind which icon
     * @param size width and height in pixels
     * @param tint colour, null follows the theme
     * @return the icon node
     */
    public static Node vector(IconKind kind, double size, Color tint) {
        Builder b = new Builder(size, tint);
        switch (kind) {
            case ADD -> b.add(b.line(.5, .2, .5, .8), b.line(.2, .5, .8, .5));
            case CLOSE -> b.add(b.line(.25, .25, .75, .75), b.line(.75, .25, .25, .75));
            case CHECK -> b.add(b.poly(false, .2, .52, .42, .74, .8, .3));
            case EDIT -> b.add(b.poly(true, .16, .84, .21, .62, .66, .17, .83, .34, .38, .79),
                    b.line(.55, .28, .72, .45));
            case DELETE -> b.add(b.line(.18, .3, .82, .3), b.line(.4, .3, .4, .18),
                    b.line(.4, .18, .6, .18), b.line(.6, .18, .6, .3),
                    b.poly(false, .26, .3, .31, .84, .69, .84, .74, .3),
                    b.line(.43, .45, .43, .7), b.line(.57, .45, .57, .7));
            case CLOCK -> b.add(b.circle(.5, .5, .38), b.poly(false, .5, .27, .5, .5, .67, .6));
            case SEARCH -> b.add(b.circle(.43, .43, .26), b.line(.62, .62, .84, .84));
            case INFO -> b.add(b.circle(.5, .5, .38), b.line(.5, .46, .5, .68), b.dot(.5, .33));
            case PENDING -> b.add(b.poly(true, .28, .14, .72, .14, .5, .5, .72, .86, .28, .86, .5, .5),
                    b.line(.22, .14, .78, .14), b.line(.22, .86, .78, .86));
            case PROGRESS -> b.add(b.arc(.5, .5, .32, 60, 270), b.tri(.82, .16, .86, .42, .6, .36));
            case DONE -> b.add(b.circle(.5, .5, .38), b.poly(false, .33, .5, .46, .63, .68, .38));
            case THEME -> b.add(b.circle(.5, .5, .36), b.half(.5, .5, .36));
            case LIST -> b.add(b.line(.34, .27, .84, .27), b.line(.34, .5, .84, .5),
                    b.line(.34, .73, .84, .73), b.dot(.17, .27), b.dot(.17, .5), b.dot(.17, .73));
            case CALENDAR -> b.add(b.poly(true, .15, .24, .85, .24, .85, .85, .15, .85),
                    b.line(.15, .44, .85, .44), b.line(.34, .12, .34, .32), b.line(.66, .12, .66, .32),
                    b.dot(.33, .62), b.dot(.5, .62), b.dot(.67, .62));
            case TAG -> b.add(b.poly(true, .14, .14, .52, .14, .88, .5, .5, .88, .14, .52), b.dot(.3, .3));
            case CAMERA -> b.add(b.poly(true, .1, .32, .3, .32, .38, .2, .62, .2, .7, .32, .9, .32, .9, .8, .1, .8),
                    b.circle(.5, .56, .15));
            case FILTER -> b.add(b.poly(true, .12, .2, .88, .2, .58, .55, .58, .82, .42, .72, .42, .55));
            case WARN -> b.add(b.poly(true, .5, .14, .88, .82, .12, .82),
                    b.line(.5, .4, .5, .6), b.dot(.5, .72));
        }
        return b.build();
    }

    private static Image load(IconKind kind) {
        String name = kind.getResourceName();
        if (name == null || MISSING.contains(kind)) {
            return null;
        }
        Image cached = CACHE.get(kind);
        if (cached != null) {
            return cached;
        }
        URL url = Icons.class.getResource("/icons/" + name + ".png");
        if (url == null) {
            MISSING.add(kind);
            return null;
        }
        Image image = new Image(url.toExternalForm(), 96, 96, true, true);
        if (image.isError()) {
            MISSING.add(kind);
            return null;
        }
        CACHE.put(kind, image);
        return image;
    }

    private static Pane frame(double size, Node content) {
        Pane pane = new Pane(content);
        pane.setPrefSize(size, size);
        pane.setMinSize(size, size);
        pane.setMaxSize(size, size);
        pane.setMouseTransparent(true);
        return pane;
    }

    /** Small helper that draws shapes in a unit square scaled to the icon size. */
    private static final class Builder {
        private final double size;
        private final Color tint;
        private final Pane pane = new Pane();
        private final double stroke;

        Builder(double size, Color tint) {
            this.size = size;
            this.tint = tint;
            this.stroke = Math.max(1.5, size * 0.09);
        }

        void add(Shape... shapes) {
            pane.getChildren().addAll(shapes);
        }

        Pane build() {
            pane.setPrefSize(size, size);
            pane.setMinSize(size, size);
            pane.setMaxSize(size, size);
            pane.setMouseTransparent(true);
            return pane;
        }

        private <T extends Shape> T outline(T shape) {
            shape.setStrokeWidth(stroke);
            shape.setStrokeLineCap(StrokeLineCap.ROUND);
            shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
            if (tint == null) {
                shape.getStyleClass().add("icon-stroke");
            } else {
                shape.setStroke(tint);
                shape.setFill(Color.TRANSPARENT);
            }
            return shape;
        }

        private <T extends Shape> T solid(T shape) {
            if (tint == null) {
                shape.getStyleClass().add("icon-fill");
            } else {
                shape.setFill(tint);
                shape.setStroke(null);
            }
            return shape;
        }

        Line line(double x1, double y1, double x2, double y2) {
            return outline(new Line(x1 * size, y1 * size, x2 * size, y2 * size));
        }

        Circle circle(double cx, double cy, double r) {
            return outline(new Circle(cx * size, cy * size, r * size));
        }

        Circle dot(double cx, double cy) {
            return solid(new Circle(cx * size, cy * size, Math.max(1.3, size * 0.055)));
        }

        Polyline poly(boolean closed, double... points) {
            int extra = closed ? 2 : 0;
            double[] scaled = new double[points.length + extra];
            for (int i = 0; i < points.length; i++) {
                scaled[i] = points[i] * size;
            }
            if (closed) {
                scaled[points.length] = points[0] * size;
                scaled[points.length + 1] = points[1] * size;
            }
            return outline(new Polyline(scaled));
        }

        Arc arc(double cx, double cy, double r, double start, double length) {
            Arc arc = new Arc(cx * size, cy * size, r * size, r * size, start, length);
            arc.setType(ArcType.OPEN);
            return outline(arc);
        }

        Polygon tri(double x1, double y1, double x2, double y2, double x3, double y3) {
            return solid(new Polygon(x1 * size, y1 * size, x2 * size, y2 * size, x3 * size, y3 * size));
        }

        Arc half(double cx, double cy, double r) {
            Arc arc = new Arc(cx * size, cy * size, r * size, r * size, 90, 180);
            arc.setType(ArcType.ROUND);
            return solid(arc);
        }
    }

    /**
     * Returns an invisible spacer with the size of an icon. Used where an icon slot
     * must keep its width.
     *
     * @param size width and height
     * @return an empty node
     */
    public static Node blank(double size) {
        Rectangle r = new Rectangle(size, size);
        r.setFill(Color.TRANSPARENT);
        return r;
    }
}
