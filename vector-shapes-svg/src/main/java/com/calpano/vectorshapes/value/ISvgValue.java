package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.api.NumberFormat;

/** An attribute value with a structure of its own. */
public interface ISvgValue {

    /** The text of the attribute, not yet XML-escaped. */
    String toSvg(NumberFormat format);

    /** An independent copy; immutable values return themselves. */
    default ISvgValue copy() {
        return this;
    }
}
