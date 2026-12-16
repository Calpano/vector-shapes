package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.api.Path;
import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;

import java.util.function.Consumer;

/** The outline for characters without a glyph. */
public final class SvgMissingGlyph extends SvgElement<SvgMissingGlyph>
        implements IDescribed<SvgMissingGlyph> {

    public SvgMissingGlyph() {
        super("missing-glyph");
    }

    @Override
    SvgMissingGlyph create() {
        return new SvgMissingGlyph();
    }

    /** The outline, y pointing up. Null if not set. */
    public Path d() {
        return get(SvgAttributes.D);
    }

    /** The outline, y pointing up. */
    public SvgMissingGlyph d(Path value) {
        return set(SvgAttributes.D, value);
    }

    /** The outline, y pointing up. Read by {@link Path#of}. */
    public SvgMissingGlyph d(String value) throws IllegalArgumentException {
        return d(Path.of(value));
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgMissingGlyph d(Consumer<Path> consumer) {
        Path value = get(SvgAttributes.D);
        if (value == null) {
            value = new Path();
        }
        consumer.accept(value);
        return set(SvgAttributes.D, value);
    }

    /** The advance width. Null if not set. */
    public Double horizAdvX() {
        return get(SvgAttributes.HORIZ_ADV_X);
    }

    /** The advance width. */
    public SvgMissingGlyph horizAdvX(double value) {
        return set(SvgAttributes.HORIZ_ADV_X, value);
    }
}
