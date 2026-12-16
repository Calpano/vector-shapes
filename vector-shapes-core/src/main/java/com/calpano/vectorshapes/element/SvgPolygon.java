package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.value.SvgPoints;

import java.util.function.Consumer;

/** A closed shape with straight sides. */
public final class SvgPolygon extends SvgElement<SvgPolygon>
        implements IShape<SvgPolygon>, IMarked<SvgPolygon> {

    public SvgPolygon() {
        super("polygon");
    }

    @Override
    SvgPolygon create() {
        return new SvgPolygon();
    }

    /** The corners. Null if not set. */
    public SvgPoints points() {
        return get(SvgAttributes.POINTS);
    }

    /** The corners. */
    public SvgPolygon points(SvgPoints value) {
        return set(SvgAttributes.POINTS, value);
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgPolygon points(Consumer<SvgPoints> consumer) {
        SvgPoints value = get(SvgAttributes.POINTS);
        if (value == null) {
            value = new SvgPoints();
        }
        consumer.accept(value);
        return set(SvgAttributes.POINTS, value);
    }
}
