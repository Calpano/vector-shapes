package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

/** One step of a filter. It makes an image, from others or from nothing. Without a region of its own it covers that of the filter. */
public interface IFilterPrimitive<S extends IElement<S>> extends IRegion<S>, IColorInterpolationFilters<S> {

    /** The name of the image, for {@code in} of later steps. Null if not set. */
    default String result() {
        return get(SvgAttributes.RESULT);
    }

    /** The name of the image, for {@code in} of later steps. */
    default S result(String value) {
        return set(SvgAttributes.RESULT, value);
    }
}
