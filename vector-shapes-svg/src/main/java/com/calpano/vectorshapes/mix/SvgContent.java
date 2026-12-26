package com.calpano.vectorshapes.mix;

import com.calpano.vectorshapes.api.Affine;
import com.calpano.vectorshapes.api.Bounds;
import com.calpano.vectorshapes.api.NumberFormat;
import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.api.PathCommand;
import com.calpano.vectorshapes.api.Transform;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgElement;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.layers.ILayerContent;
import com.calpano.vectorshapes.layers.ViewMixer;
import com.calpano.vectorshapes.measure.SvgBounds;
import com.calpano.vectorshapes.value.SvgColor;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgPoint;
import com.calpano.vectorshapes.value.SvgPoints;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * An element as the content of a layer. Its id, transform and opacity are those of the layer, and not in the element; see
 * {@link SvgLayers}.
 * <p>
 * Mixes numbers, colors, paths, points, and children by their position. Text, and elements with different tags, come from
 * the base.
 *
 * @param element not to be changed
 */
public record SvgContent(SvgElement<?> element) implements ILayerContent {

    private static final Set<String> COLORS = Set.of("fill", "stroke", "color", "stop-color", "flood-color",
            "lighting-color", "solid-color", "viewport-fill");

    /** Not to be mixed, although their text may look like a number. */
    private static final Set<String> NAMES = Set.of("id", "xml:id", "class", "style", "href", "xlink:href", "cursor",
            "pointer-events", "transform", "tabindex");

    @Override
    public SvgContent mix(ILayerContent other, double t) {
        if (!(other instanceof SvgContent svg) || t == 0 || svg.element == element
                || !element.tag().equals(svg.element.tag())) {
            return this;
        }
        SvgElement<?> result = element.copy();
        mixInto(result, svg.element, t);
        return new SvgContent(result);
    }

    /** Exact, without strokes and text, see {@link SvgBounds#DEFAULT}. */
    @Override
    public Bounds bounds(Affine affine) {
        return SvgBounds.DEFAULT.below(element, affine);
    }

    /** That of the element, typed or as text; without steps if there is none, or it cannot be read. */
    static SvgTransform transformOf(SvgElement<?> element) {
        SvgTransform transform = element.get(SvgAttributes.TRANSFORM);
        String text = transform == null ? element.attribute("transform") : null;
        if (text != null) {
            try {
                return SvgTransform.parse(text);
            } catch (IllegalArgumentException e) {
                // such as none: no steps
            }
        }
        return transform == null ? new SvgTransform() : transform;
    }

    /** That of the element, typed or as text; 1 if there is none, or it cannot be read. */
    static double opacityOf(SvgElement<?> element) {
        Double opacity = element.get(SvgAttributes.OPACITY);
        if (opacity != null) {
            return opacity;
        }
        SvgLength number = element.lengthOf("opacity");
        if (number == null) {
            return 1;
        }
        return number.unit() == SvgLength.Unit.PERCENT ? number.value() / 100 : number.value();
    }

    /** {@code ref(svg)} is no transform in the usual sense, and cannot be mixed. */
    static boolean hasRef(SvgTransform transform) {
        return transform.toTransform().steps().size() < transform.steps().size();
    }

    private static void mixInto(SvgElement<?> base, SvgElement<?> other, double t) {
        if (!base.tag().equals(other.tag())) {
            return;
        }
        mixTransforms(base, other, t);
        Set<String> names = new LinkedHashSet<>(base.attributeNames());
        names.addAll(other.attributeNames());
        for (String name : names) {
            if (!NAMES.contains(name) && !name.startsWith("data-")) {
                mixAttribute(base, other, name, t);
            }
        }
        mixChildren(base, other, t);
    }

    private static void mixTransforms(SvgElement<?> base, SvgElement<?> other, double t) {
        SvgTransform a = transformOf(base);
        SvgTransform b = transformOf(other);
        if (hasRef(a) || hasRef(b)) {
            return;
        }
        Transform from = a.toTransform();
        Transform mixed = from.mix(b.toTransform(), t);
        if (mixed != from) {
            base.set(SvgAttributes.TRANSFORM, SvgTransform.of(mixed));
        }
    }

    /** Children belong together by their position. Those with an id are usually not here, but in layers of their own. */
    private static void mixChildren(SvgElement<?> base, SvgElement<?> other, double t) {
        List<SvgNode> as = new ArrayList<>(base.children());
        List<SvgNode> bs = other.children();
        for (int i = 0; i < as.size(); i++) {
            if (!(as.get(i) instanceof SvgElement<?> a)) {
                continue;
            }
            if (i >= bs.size()) {
                if (opacityOf(a) * (1 - t) > ViewMixer.INVISIBLE) {
                    fade(a, 1 - t);
                } else {
                    a.detach();
                }
            } else if (bs.get(i) instanceof SvgElement<?> b) {
                mixInto(a, b, t);
            }
        }
        for (int i = as.size(); i < bs.size(); i++) {
            if (bs.get(i) instanceof SvgElement<?> b && opacityOf(b) * t > ViewMixer.INVISIBLE) {
                SvgElement<?> added = b.copy();
                fade(added, t);
                base.add(added);
            }
        }
    }

    private static void fade(SvgElement<?> element, double factor) {
        element.set(SvgAttributes.OPACITY, opacityOf(element) * factor);
    }

    private static void mixAttribute(SvgElement<?> base, SvgElement<?> other, String name, double t) {
        if (name.equals("opacity")) {
            double a = opacityOf(base);
            double b = opacityOf(other);
            if (a != b) {
                base.set(SvgAttributes.OPACITY, mix(a, b, t));
            }
            return;
        }
        String a = base.attribute(name);
        String b = other.attribute(name);
        if (b == null || b.equals(a)) {
            return;
        }
        if (a == null) {
            base.attribute(name, b);
            return;
        }
        String mixed = null;
        try {
            if (COLORS.contains(name)) {
                mixed = mixColors(a, b, t);
            } else if (name.equals("d")) {
                mixed = mixPaths(Path.of(a), Path.of(b), t);
            } else if (name.equals("points")) {
                mixed = mixPoints(SvgPoints.parse(a).list(), SvgPoints.parse(b).list(), t);
            } else {
                mixed = mixLengths(base.lengthOf(name), other.lengthOf(name), t);
            }
        } catch (IllegalArgumentException e) {
            // not of a kind that can be mixed, such as url(#gradient): keep that of the base
        }
        if (mixed != null) {
            base.attribute(name, mixed);
        }
    }

    private static double mix(double a, double b, double t) {
        return a + (b - a) * t;
    }

    private static String mixLengths(SvgLength a, SvgLength b, double t) {
        if (a == null || b == null || a.unit() != b.unit()) {
            return null;
        }
        return new SvgLength(mix(a.value(), b.value(), t), a.unit()).toSvg(NumberFormat.DEFAULT);
    }

    private static String mixColors(String textA, String textB, double t) {
        boolean noA = textA.equals("none");
        boolean noB = textB.equals("none");
        // none is the other color, but transparent
        SvgColor a = SvgColor.of(noA ? textB : textA);
        SvgColor b = SvgColor.of(noB ? textA : textB);
        double alpha = mix(noA ? 0 : a.alpha(), noB ? 0 : b.alpha(), t);
        return new SvgColor(channel(a.red(), b.red(), t), channel(a.green(), b.green(), t),
                channel(a.blue(), b.blue(), t)).withAlpha(Math.max(0, Math.min(1, alpha))).toSvg(NumberFormat.DEFAULT);
    }

    private static int channel(int a, int b, double t) {
        return (int) Math.max(0, Math.min(255, Math.floor(mix(a, b, t) + 0.5)));
    }

    /** Null if there are not as many. */
    private static String mixPoints(List<SvgPoint> a, List<SvgPoint> b, double t) {
        if (a.size() != b.size()) {
            return null;
        }
        SvgPoints mixed = new SvgPoints();
        for (int i = 0; i < a.size(); i++) {
            mixed.add(mix(a.get(i).x(), b.get(i).x(), t), mix(a.get(i).y(), b.get(i).y(), t));
        }
        return mixed.toSvg(NumberFormat.DEFAULT);
    }

    /** Null if the commands are not the same. */
    private static String mixPaths(Path a, Path b, double t) {
        if (a.commands().size() != b.commands().size()) {
            return null;
        }
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < a.commands().size(); i++) {
            PathCommand ca = a.commands().get(i);
            PathCommand cb = b.commands().get(i);
            if (ca.type() != cb.type() || ca.relative() != cb.relative()) {
                return null;
            }
            List<Double> arguments = new ArrayList<>();
            for (int j = 0; j < ca.arguments().size(); j++) {
                boolean flag = ca.type() == PathCommand.Type.ARC && (j == 3 || j == 4);
                double value = ca.arguments().get(j);
                arguments.add(flag ? value : mix(value, cb.arguments().get(j), t));
            }
            text.append(new PathCommand(ca.type(), ca.relative(), arguments).toText(NumberFormat.DEFAULT));
        }
        return text.toString();
    }
}
