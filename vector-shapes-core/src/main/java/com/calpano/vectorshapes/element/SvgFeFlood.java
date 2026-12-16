package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.IColor;

/** An image of one color. */
public final class SvgFeFlood extends SvgElement<SvgFeFlood>
        implements IFilterPrimitive<SvgFeFlood>, IAttributeAnimatable<SvgFeFlood> {

    public SvgFeFlood() {
        super("feFlood");
    }

    @Override
    SvgFeFlood create() {
        return new SvgFeFlood();
    }

    /** The color. Black if not set. Null if not set. */
    public IColor floodColor() {
        return get(SvgAttributes.FLOOD_COLOR);
    }

    /** The color. Black if not set. */
    public SvgFeFlood floodColor(IColor value) {
        return set(SvgAttributes.FLOOD_COLOR, value);
    }

    /** The color. Black if not set. Read by {@link IColor#of}. */
    public SvgFeFlood floodColor(String value) {
        return set(SvgAttributes.FLOOD_COLOR, IColor.of(value));
    }

    /** The opacity, 0 to 1. 1 if not set. Null if not set. */
    public Double floodOpacity() {
        return get(SvgAttributes.FLOOD_OPACITY);
    }

    /** The opacity, 0 to 1. 1 if not set. */
    public SvgFeFlood floodOpacity(double value) {
        return set(SvgAttributes.FLOOD_OPACITY, value);
    }
}
