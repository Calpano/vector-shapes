package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

/** An element that can be made translucent as a whole, with all it contains. */
public interface IOpacity<S extends IElement<S>> extends IElement<S> {

    /** The opacity, 0 to 1. SVG Tiny 1.2 has it for images only. Null if not set. */
    default Double opacity() {
        return get(SvgAttributes.OPACITY);
    }

    /** The opacity, 0 to 1. SVG Tiny 1.2 has it for images only. */
    default S opacity(double value) {
        return set(SvgAttributes.OPACITY, value);
    }
}
