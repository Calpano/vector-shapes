package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.value.SvgPathData;

import java.util.function.Consumer;

/** Any outline of lines and Bézier curves. */
public final class SvgPath extends SvgElement<SvgPath>
        implements IShape<SvgPath>, IMarked<SvgPath> {

    public SvgPath() {
        super("path");
    }

    @Override
    SvgPath create() {
        return new SvgPath();
    }

    /** The outline. Null if not set. */
    public SvgPathData d() {
        return get(SvgAttributes.D);
    }

    /** The outline. */
    public SvgPath d(SvgPathData value) {
        return set(SvgAttributes.D, value);
    }

    /** The outline. Read by {@link SvgPathData#of}. */
    public SvgPath d(String value) throws IllegalArgumentException {
        return d(SvgPathData.of(value));
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgPath d(Consumer<SvgPathData> consumer) {
        SvgPathData value = get(SvgAttributes.D);
        if (value == null) {
            value = new SvgPathData();
        }
        consumer.accept(value);
        return set(SvgAttributes.D, value);
    }

    /** The length of the path as its author sees it. Null if not set. */
    public Double pathLength() {
        return get(SvgAttributes.PATH_LENGTH);
    }

    /** The length of the path as its author sees it. */
    public SvgPath pathLength(double value) {
        return set(SvgAttributes.PATH_LENGTH, value);
    }
}
