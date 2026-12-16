package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.value.SvgPathData;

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
    public SvgPathData d() {
        return get(SvgAttributes.D);
    }

    /** The outline, y pointing up. */
    public SvgMissingGlyph d(SvgPathData value) {
        return set(SvgAttributes.D, value);
    }

    /** The outline, y pointing up. Read by {@link SvgPathData#of}. */
    public SvgMissingGlyph d(String value) throws IllegalArgumentException {
        return d(SvgPathData.of(value));
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    public SvgMissingGlyph d(Consumer<SvgPathData> consumer) {
        SvgPathData value = get(SvgAttributes.D);
        if (value == null) {
            value = new SvgPathData();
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
