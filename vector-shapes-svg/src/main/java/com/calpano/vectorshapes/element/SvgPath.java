package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IShape;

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
    public Path d() {
        return get(SvgAttributes.D);
    }

    /** The outline. */
    public SvgPath d(Path value) {
        return set(SvgAttributes.D, value);
    }

    /** The outline. Read by {@link Path#of}. */
    public SvgPath d(String value) throws IllegalArgumentException {
        return d(Path.of(value));
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgPath d(Consumer<Path> consumer) {
        Path value = get(SvgAttributes.D);
        if (value == null) {
            value = new Path();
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
