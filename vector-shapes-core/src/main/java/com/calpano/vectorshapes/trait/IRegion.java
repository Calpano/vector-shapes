package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

/** An element that covers a rectangle, and has a default that depends on its kind. */
public interface IRegion<S extends IElement<S>> extends IElement<S> {

    /** The left side. Null if not set. */
    default Double x() {
        return get(SvgAttributes.X);
    }

    /** The left side. */
    default S x(double value) {
        return set(SvgAttributes.X, value);
    }

    /** The top side. Null if not set. */
    default Double y() {
        return get(SvgAttributes.Y);
    }

    /** The top side. */
    default S y(double value) {
        return set(SvgAttributes.Y, value);
    }

    /** The width. Null if not set. */
    default Double width() {
        return get(SvgAttributes.WIDTH);
    }

    /** The width. */
    default S width(double value) {
        return set(SvgAttributes.WIDTH, value);
    }

    /** The height. Null if not set. */
    default Double height() {
        return get(SvgAttributes.HEIGHT);
    }

    /** The height. */
    default S height(double value) {
        return set(SvgAttributes.HEIGHT, value);
    }
}
