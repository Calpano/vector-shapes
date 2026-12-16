package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.ColorInterpolation;

/** A filter or a part of it. */
public interface IColorInterpolationFilters<S extends IElement<S>> extends IElement<S> {

    /** The color space to calculate in; linear RGB if neither this nor a parent sets it. Null if not set. */
    default ColorInterpolation colorInterpolationFilters() {
        return get(SvgAttributes.COLOR_INTERPOLATION_FILTERS);
    }

    /** The color space to calculate in; linear RGB if neither this nor a parent sets it. */
    default S colorInterpolationFilters(ColorInterpolation value) {
        return set(SvgAttributes.COLOR_INTERPOLATION_FILTERS, value);
    }
}
