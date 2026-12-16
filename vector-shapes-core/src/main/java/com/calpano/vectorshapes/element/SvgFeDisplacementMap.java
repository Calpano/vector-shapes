package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput2;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.Keywords.ChannelSelector;

/** Moves the pixels of {@code in} by the colors of {@code in2}. */
public final class SvgFeDisplacementMap extends SvgElement<SvgFeDisplacementMap>
        implements IFilterPrimitive<SvgFeDisplacementMap>, IFilterInput2<SvgFeDisplacementMap>, IAttributeAnimatable<SvgFeDisplacementMap> {

    public SvgFeDisplacementMap() {
        super("feDisplacementMap");
    }

    @Override
    SvgFeDisplacementMap create() {
        return new SvgFeDisplacementMap();
    }

    /** How far to move them at most, twice. 0 if not set. */
    public double scale() {
        return number(SvgAttributes.SCALE, 0);
    }

    /** How far to move them at most, twice. */
    public SvgFeDisplacementMap scale(double value) {
        return set(SvgAttributes.SCALE, value);
    }

    /** The channel that moves them sideways. Alpha if not set. Null if not set. */
    public ChannelSelector xChannelSelector() {
        return get(SvgAttributes.X_CHANNEL_SELECTOR);
    }

    /** The channel that moves them sideways. Alpha if not set. */
    public SvgFeDisplacementMap xChannelSelector(ChannelSelector value) {
        return set(SvgAttributes.X_CHANNEL_SELECTOR, value);
    }

    /** The channel that moves them up and down. Alpha if not set. Null if not set. */
    public ChannelSelector yChannelSelector() {
        return get(SvgAttributes.Y_CHANNEL_SELECTOR);
    }

    /** The channel that moves them up and down. Alpha if not set. */
    public SvgFeDisplacementMap yChannelSelector(ChannelSelector value) {
        return set(SvgAttributes.Y_CHANNEL_SELECTOR, value);
    }
}
