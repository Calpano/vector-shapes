package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.SvgAspectRatio;

/** An element that fits content into its size. */
public interface IAspectRatio<S extends IElement<S>> extends IElement<S> {

    /** How to fit it; centered and undistorted if not set. Null if not set. */
    default SvgAspectRatio preserveAspectRatio() {
        return get(SvgAttributes.PRESERVE_ASPECT_RATIO);
    }

    /** How to fit it; centered and undistorted if not set. */
    default S preserveAspectRatio(SvgAspectRatio value) {
        return set(SvgAttributes.PRESERVE_ASPECT_RATIO, value);
    }
}
