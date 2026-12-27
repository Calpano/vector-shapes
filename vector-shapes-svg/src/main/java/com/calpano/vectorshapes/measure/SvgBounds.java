package com.calpano.vectorshapes.measure;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgPoint;
import com.calpano.vectorshapes.value.SvgPoints;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * How far a drawing reaches, in user units: the boxes of shapes, paths, images and uses, after their transforms.
 * Immutable; each {@code with} gives a new one. Works with values typed or kept as text, so also after
 * {@code SvgParser.withTypedValues(false)}.
 * <p>
 * Counted: {@code rect}, {@code circle}, {@code ellipse}, {@code line}, {@code polyline}, {@code polygon}, {@code path},
 * {@code image}, {@code foreignObject}, {@code use}, and text if {@link #withText} measures it. Not counted: what is not
 * drawn where it stands, such as {@code defs}, {@code clipPath}, {@code mask}, {@code marker}, {@code pattern} and
 * {@code symbol}, and elements with {@code display="none"}. Clips, masks, filters and markers do not change the box. A
 * nested {@code svg} counts as a group: its {@code x}, {@code y} and {@code viewBox} are not applied. Lengths in
 * {@code %}, {@code em} or {@code ex} count as 0.
 */
public final class SvgBounds {

    /** Exact curves and arcs, no stroke, no text. */
    public static final SvgBounds DEFAULT = new SvgBounds(Path.Curves.EXACT, Path.Arcs.EXACT, false, e -> null);

    /** Elements whose content is not drawn where it stands. */
    private static final List<String> NOT_DRAWN = List.of("defs", "clipPath", "mask", "marker", "pattern", "symbol",
            "linearGradient", "radialGradient", "filter", "font", "font-face", "title", "desc", "metadata", "style",
            "script", "solidColor");

    private final Path.Curves curves;
    private final Path.Arcs arcs;
    private final boolean stroke;
    private final Function<SvgElement<?>, Bounds> text;

    private SvgBounds(Path.Curves curves, Path.Arcs arcs, boolean stroke, Function<SvgElement<?>, Bounds> text) {
        this.curves = curves;
        this.arcs = arcs;
        this.stroke = stroke;
        this.text = text;
    }

    /** How Bézier curves in paths count; {@link Path.Curves#EXACT} by default. */
    public SvgBounds withCurves(Path.Curves value) {
        return new SvgBounds(value, arcs, stroke, text);
    }

    /** How arcs in paths count; {@link Path.Arcs#EXACT} by default. Circles, ellipses and round corners are exact. */
    public SvgBounds withArcs(Path.Arcs value) {
        return new SvgBounds(curves, value, stroke, text);
    }

    /**
     * Whether half the stroke width is added around each shape that has a stroke, scaled by its transform. Miters and
     * caps that reach further are not counted.
     */
    public SvgBounds withStroke(boolean value) {
        return new SvgBounds(curves, arcs, value, text);
    }

    /**
     * Measures {@code text} and {@code textArea} elements: gives the box of one in its own user units, before its
     * transform, or null to leave it out. Their children are not looked at, so for a
     * {@code textPath} it is up to the function to follow the path. By default text is left out.
     */
    public SvgBounds withText(Function<SvgElement<?>, Bounds> value) {
        return new SvgBounds(curves, arcs, stroke, value);
    }

    /** The box of the element alone, without its children, after its own transform; in its parent's user units. */
    public Bounds of(SvgElement<?> element) {
        return own(element, transform(element), new ArrayList<>());
    }

    /** The box of the element and all below it, after their transforms; in the element's parent's user units. */
    public Bounds below(SvgElement<?> element) {
        return below(element, Affine.IDENTITY);
    }

    /** As {@link #below(SvgElement)}, after another matrix, which is applied after the element's own transform. */
    public Bounds below(SvgElement<?> element, Affine outer) {
        return below(element, outer, new ArrayList<>());
    }

    private Bounds below(SvgElement<?> element, Affine outer, List<SvgElement<?>> using) {
        if (isHidden(element)) {
            return Bounds.EMPTY;
        }
        Affine affine = outer.times(transform(element));
        Bounds bounds = own(element, affine, using);
        if (isText(element) || element.tag().equals("use")) {
            return bounds;
        }
        for (SvgNode node : element.children()) {
            if (node instanceof SvgElement<?> child) {
                bounds = bounds.union(below(child, affine, using));
            }
        }
        return bounds;
    }

    private static boolean isHidden(SvgElement<?> element) {
        return NOT_DRAWN.contains(element.tag()) || "none".equals(trimmed(element.styleOrAttribute("display")));
    }

    private static boolean isText(SvgElement<?> element) {
        return element.tag().equals("text") || element.tag().equals("textArea");
    }

    /** The element's own shape after the matrix, which already holds its transform. */
    private Bounds own(SvgElement<?> element, Affine affine, List<SvgElement<?>> using) {
        if (isHidden(element)) {
            return Bounds.EMPTY;
        }
        Bounds bounds;
        switch (element.tag()) {
            case "rect":
                bounds = rect(element).bounds(affine, Path.Curves.EXACT, Path.Arcs.EXACT);
                break;
            case "circle":
                double r = length(element, "r");
                bounds = ellipse(length(element, "cx"), length(element, "cy"), r, r).bounds(affine, Path.Curves.EXACT,
                        Path.Arcs.EXACT);
                break;
            case "ellipse":
                bounds = ellipse(length(element, "cx"), length(element, "cy"), length(element, "rx"),
                        length(element, "ry")).bounds(affine, Path.Curves.EXACT, Path.Arcs.EXACT);
                break;
            case "line":
                bounds = new Path().moveTo(length(element, "x1"), length(element, "y1"))
                        .lineTo(length(element, "x2"), length(element, "y2")).bounds(affine, curves, arcs);
                break;
            case "polyline":
            case "polygon":
                bounds = points(element).bounds(affine, curves, arcs);
                break;
            case "path":
                bounds = path(element).bounds(affine, curves, arcs);
                break;
            case "image":
            case "foreignObject":
                bounds = box(element, affine);
                break;
            case "use":
                return use(element, affine, using);
            default:
                if (!isText(element)) {
                    return Bounds.EMPTY;
                }
                Bounds measured = text.apply(element);
                return measured == null ? Bounds.EMPTY : measured.transformed(affine);
        }
        return stroke ? stroked(element, affine, bounds) : bounds;
    }

    private static Bounds box(SvgElement<?> element, Affine affine) {
        double width = length(element, "width");
        double height = length(element, "height");
        if (width <= 0 || height <= 0) {
            return Bounds.EMPTY;
        }
        return Bounds.of(length(element, "x"), length(element, "y"), width, height).transformed(affine);
    }

    /** The element it refers to, moved by x and y; nothing if it refers to itself or to a use on the way there. */
    private Bounds use(SvgElement<?> use, Affine affine, List<SvgElement<?>> using) {
        String href = use.attribute("xlink:href");
        if (href == null) {
            href = use.attribute("href");
        }
        if (href == null || !href.startsWith("#") || using.contains(use)) {
            return Bounds.EMPTY;
        }
        SvgElement<?> root = use;
        while (root.parent() != null) {
            root = root.parent();
        }
        SvgElement<?> target = root.findById(href.substring(1));
        if (target == null) {
            return Bounds.EMPTY;
        }
        using.add(use);
        Affine moved = affine.times(Affine.translate(length(use, "x"), length(use, "y")));
        Bounds bounds = target.tag().equals("symbol") ? symbol(target, moved, using) : below(target, moved, using);
        using.remove(using.size() - 1);
        return bounds;
    }

    /** What a symbol holds, which is drawn where a use refers to it; its viewBox is not applied. */
    private Bounds symbol(SvgElement<?> symbol, Affine affine, List<SvgElement<?>> using) {
        Bounds bounds = Bounds.EMPTY;
        for (SvgNode node : symbol.children()) {
            if (node instanceof SvgElement<?> child) {
                bounds = bounds.union(below(child, affine, using));
            }
        }
        return bounds;
    }

    /** Half the stroke width more on each side, if the element or a parent sets a stroke. */
    private static Bounds stroked(SvgElement<?> element, Affine affine, Bounds bounds) {
        String paint = inherited(element, "stroke");
        if (bounds.isEmpty() || paint == null || paint.equals("none")) {
            return bounds;
        }
        String width = inherited(element, "stroke-width");
        double strokeWidth = 1;
        if (width != null) {
            try {
                Double units = SvgLength.parse(width).userUnits();
                strokeWidth = units == null ? 0 : units;
            } catch (IllegalArgumentException e) {
                strokeWidth = 1;
            }
        }
        return bounds.grown(strokeWidth / 2 * affine.scale());
    }

    private static String inherited(SvgElement<?> element, String property) {
        for (SvgElement<?> e = element; e != null; e = e.parent()) {
            String value = trimmed(e.styleOrAttribute(property));
            if (value != null && !value.equals("inherit")) {
                return value;
            }
        }
        return null;
    }

    private static String trimmed(String value) {
        return value == null ? null : value.trim();
    }

    private static Affine transform(SvgElement<?> element) {
        String text = element.attribute("transform");
        if (text == null) {
            return Affine.IDENTITY;
        }
        try {
            return SvgTransform.parse(text).affine();
        } catch (IllegalArgumentException e) {
            return Affine.IDENTITY;
        }
    }

    /** In user units; 0 if not set, not a length, or relative to the font or the viewport. */
    private static double length(SvgElement<?> element, String name) {
        SvgLength length = element.lengthOf(name);
        Double units = length == null ? null : length.userUnits();
        return units == null ? 0 : units;
    }

    private static Path rect(SvgElement<?> element) {
        double x = length(element, "x");
        double y = length(element, "y");
        double width = length(element, "width");
        double height = length(element, "height");
        if (width <= 0 || height <= 0) {
            return new Path();
        }
        boolean hasRx = element.lengthOf("rx") != null;
        boolean hasRy = element.lengthOf("ry") != null;
        double rx = hasRx ? length(element, "rx") : length(element, "ry");
        double ry = hasRy ? length(element, "ry") : rx;
        rx = Math.min(Math.max(rx, 0), width / 2);
        ry = Math.min(Math.max(ry, 0), height / 2);
        if (rx == 0 || ry == 0) {
            return new Path().moveTo(x, y).horizontalTo(x + width).verticalTo(y + height).horizontalTo(x).close();
        }
        return new Path().moveTo(x + rx, y).horizontalTo(x + width - rx).arcTo(rx, ry, 0, false, true, x + width, y + ry)
                .verticalTo(y + height - ry).arcTo(rx, ry, 0, false, true, x + width - rx, y + height)
                .horizontalTo(x + rx).arcTo(rx, ry, 0, false, true, x, y + height - ry)
                .verticalTo(y + ry).arcTo(rx, ry, 0, false, true, x + rx, y).close();
    }

    private static Path ellipse(double cx, double cy, double rx, double ry) {
        if (rx <= 0 || ry <= 0) {
            return new Path();
        }
        return new Path().moveTo(cx - rx, cy).arcTo(rx, ry, 0, true, false, cx + rx, cy)
                .arcTo(rx, ry, 0, true, false, cx - rx, cy).close();
    }

    private static Path points(SvgElement<?> element) {
        String text = element.attribute("points");
        Path path = new Path();
        if (text == null) {
            return path;
        }
        try {
            boolean first = true;
            for (SvgPoint point : SvgPoints.parse(text).list()) {
                if (first) {
                    path.moveTo(point.x(), point.y());
                    first = false;
                } else {
                    path.lineTo(point.x(), point.y());
                }
            }
        } catch (IllegalArgumentException e) {
            return new Path();
        }
        return path;
    }

    private static Path path(SvgElement<?> element) {
        String text = element.attribute("d");
        if (text == null) {
            return new Path();
        }
        try {
            return Path.of(text);
        } catch (IllegalArgumentException e) {
            return new Path();
        }
    }
}
