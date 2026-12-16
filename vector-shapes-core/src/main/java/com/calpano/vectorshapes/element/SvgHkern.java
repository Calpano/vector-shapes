package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IDescribed;

/** A correction of the distance of two glyphs. */
public final class SvgHkern extends SvgElement<SvgHkern>
        implements IDescribed<SvgHkern> {

    public SvgHkern() {
        super("hkern");
    }

    @Override
    SvgHkern create() {
        return new SvgHkern();
    }

    /** The first glyph, by characters. Null if not set. */
    public String u1() {
        return get(SvgAttributes.U1);
    }

    /** The first glyph, by characters. */
    public SvgHkern u1(String value) {
        return set(SvgAttributes.U1, value);
    }

    /** The first glyph, by name. Null if not set. */
    public String g1() {
        return get(SvgAttributes.G1);
    }

    /** The first glyph, by name. */
    public SvgHkern g1(String value) {
        return set(SvgAttributes.G1, value);
    }

    /** The second glyph, by characters. Null if not set. */
    public String u2() {
        return get(SvgAttributes.U2);
    }

    /** The second glyph, by characters. */
    public SvgHkern u2(String value) {
        return set(SvgAttributes.U2, value);
    }

    /** The second glyph, by name. Null if not set. */
    public String g2() {
        return get(SvgAttributes.G2);
    }

    /** The second glyph, by name. */
    public SvgHkern g2(String value) {
        return set(SvgAttributes.G2, value);
    }

    /** How much closer they are. Null if not set. */
    public Double k() {
        return get(SvgAttributes.K);
    }

    /** How much closer they are. */
    public SvgHkern k(double value) {
        return set(SvgAttributes.K, value);
    }
}
