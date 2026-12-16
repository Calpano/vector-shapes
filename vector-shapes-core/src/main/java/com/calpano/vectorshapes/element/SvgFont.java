package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IExternal;

import java.util.function.Consumer;

/** A font made of glyphs. */
public final class SvgFont extends SvgElement<SvgFont>
        implements IExternal<SvgFont>, IDescribed<SvgFont> {

    public SvgFont() {
        super("font");
    }

    @Override
    SvgFont create() {
        return new SvgFont();
    }

    /** The default advance width. Null if not set. */
    public Double horizAdvX() {
        return get(SvgAttributes.HORIZ_ADV_X);
    }

    /** The default advance width. */
    public SvgFont horizAdvX(double value) {
        return set(SvgAttributes.HORIZ_ADV_X, value);
    }

    /** The x coordinate of a glyph's origin. 0 if not set. */
    public double horizOriginX() {
        return number(SvgAttributes.HORIZ_ORIGIN_X, 0);
    }

    /** The x coordinate of a glyph's origin. */
    public SvgFont horizOriginX(double value) {
        return set(SvgAttributes.HORIZ_ORIGIN_X, value);
    }

    /** Appends {@code font-face} and returns it. */
    public SvgFontFace addFontFace() {
        return add(new SvgFontFace());
    }

    /** Appends {@code font-face}, hands it to the consumer, and returns it. */
    public SvgFontFace addFontFace(Consumer<SvgFontFace> consumer) {
        return add(new SvgFontFace(), consumer);
    }

    /** Appends {@code glyph} and returns it. */
    public SvgGlyph addGlyph() {
        return add(new SvgGlyph());
    }

    /** Appends {@code glyph}, hands it to the consumer, and returns it. */
    public SvgGlyph addGlyph(Consumer<SvgGlyph> consumer) {
        return add(new SvgGlyph(), consumer);
    }

    /** Appends {@code missing-glyph} and returns it. */
    public SvgMissingGlyph addMissingGlyph() {
        return add(new SvgMissingGlyph());
    }

    /** Appends {@code missing-glyph}, hands it to the consumer, and returns it. */
    public SvgMissingGlyph addMissingGlyph(Consumer<SvgMissingGlyph> consumer) {
        return add(new SvgMissingGlyph(), consumer);
    }

    /** Appends {@code hkern} and returns it. */
    public SvgHkern addHkern() {
        return add(new SvgHkern());
    }

    /** Appends {@code hkern}, hands it to the consumer, and returns it. */
    public SvgHkern addHkern(Consumer<SvgHkern> consumer) {
        return add(new SvgHkern(), consumer);
    }
}
