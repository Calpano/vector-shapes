package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.StitchTiles;
import com.calpano.vectorshapes.value.Keywords.TurbulenceType;

import java.util.List;

/** An image of noise, like clouds or marble. */
public final class SvgFeTurbulence extends SvgElement<SvgFeTurbulence>
        implements IFilterPrimitive<SvgFeTurbulence>, IAttributeAnimatable<SvgFeTurbulence> {

    public SvgFeTurbulence() {
        super("feTurbulence");
    }

    @Override
    SvgFeTurbulence create() {
        return new SvgFeTurbulence();
    }

    /** The kind of noise. Turbulence if not set. Null if not set. */
    public TurbulenceType type() {
        return get(SvgAttributes.TURBULENCE_TYPE);
    }

    /** The kind of noise. Turbulence if not set. */
    public SvgFeTurbulence type(TurbulenceType value) {
        return set(SvgAttributes.TURBULENCE_TYPE, value);
    }

    /** How fine the noise is; 0.01 is coarse, 0.5 is fine. One number, or one for x and one for y. Null if not set. */
    public List<Double> baseFrequency() {
        return get(SvgAttributes.BASE_FREQUENCY);
    }

    /** How fine the noise is; 0.01 is coarse, 0.5 is fine. The same for x and y. */
    public SvgFeTurbulence baseFrequency(double value) {
        return set(SvgAttributes.BASE_FREQUENCY, List.of(value));
    }

    /** How fine the noise is; 0.01 is coarse, 0.5 is fine. */
    public SvgFeTurbulence baseFrequency(double x, double y) {
        return set(SvgAttributes.BASE_FREQUENCY, List.of(x, y));
    }

    /** How many layers of ever finer noise. 1 if not set. */
    public int numOctaves() {
        return (int) number(SvgAttributes.NUM_OCTAVES, 1);
    }

    /** How many layers of ever finer noise. */
    public SvgFeTurbulence numOctaves(int value) {
        return set(SvgAttributes.NUM_OCTAVES, (double) value);
    }

    /** Where the random numbers start. 0 if not set. */
    public double seed() {
        return number(SvgAttributes.SEED, 0);
    }

    /** Where the random numbers start. */
    public SvgFeTurbulence seed(double value) {
        return set(SvgAttributes.SEED, value);
    }

    /** Whether the edges fit together. They do not if not set. Null if not set. */
    public StitchTiles stitchTiles() {
        return get(SvgAttributes.STITCH_TILES);
    }

    /** Whether the edges fit together. They do not if not set. */
    public SvgFeTurbulence stitchTiles(StitchTiles value) {
        return set(SvgAttributes.STITCH_TILES, value);
    }
}
