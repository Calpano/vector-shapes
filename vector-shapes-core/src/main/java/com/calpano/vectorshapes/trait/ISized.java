package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.SvgLength;

/** An element with a size. */
public interface ISized<S extends IElement<S>> extends IElement<S> {

    /** Zero hides the element. 0 if not set. */
    default double width() {
        return number(SvgAttributes.WIDTH, 0);
    }

    /** Zero hides the element. */
    default S width(double value) {
        return set(SvgAttributes.WIDTH, value);
    }

    /** Zero hides the element. */
    default S width(SvgLength value) {
        return length(SvgAttributes.WIDTH, value);
    }

    /** Zero hides the element. 0 if not set. */
    default double height() {
        return number(SvgAttributes.HEIGHT, 0);
    }

    /** Zero hides the element. */
    default S height(double value) {
        return set(SvgAttributes.HEIGHT, value);
    }

    /** Zero hides the element. */
    default S height(SvgLength value) {
        return length(SvgAttributes.HEIGHT, value);
    }
}
