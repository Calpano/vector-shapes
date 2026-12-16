package com.calpano.vectorshapes.value;

import com.calpano.vectorshapes.write.SvgNumberFormat;

/** An attribute value with a structure of its own. */
public interface ISvgValue {

    /** The text of the attribute, not yet XML-escaped. */
    String toSvg(SvgNumberFormat format);

    /** An independent copy; immutable values return themselves. */
    default ISvgValue copy() {
        return this;
    }
}
