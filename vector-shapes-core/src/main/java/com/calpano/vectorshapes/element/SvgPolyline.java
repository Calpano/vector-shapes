package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.value.SvgPoints;

import java.util.function.Consumer;

/** A line through several points. */
public final class SvgPolyline extends SvgElement<SvgPolyline>
        implements IShape<SvgPolyline>, IMarked<SvgPolyline> {

    public SvgPolyline() {
        super("polyline");
    }

    @Override
    SvgPolyline create() {
        return new SvgPolyline();
    }

    /** The points. Null if not set. */
    public SvgPoints points() {
        return get(SvgAttributes.POINTS);
    }

    /** The points. */
    public SvgPolyline points(SvgPoints value) {
        return set(SvgAttributes.POINTS, value);
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgPolyline points(Consumer<SvgPoints> consumer) {
        SvgPoints value = get(SvgAttributes.POINTS);
        if (value == null) {
            value = new SvgPoints();
        }
        consumer.accept(value);
        return set(SvgAttributes.POINTS, value);
    }
}
