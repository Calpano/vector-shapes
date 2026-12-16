package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

/** An element that refers to other resources. */
public interface IExternal<S extends IElement<S>> extends IElement<S> {

    /** Whether the drawing is in error without the resources. Null if not set. */
    default Boolean externalResourcesRequired() {
        return get(SvgAttributes.EXTERNAL_RESOURCES_REQUIRED);
    }

    /** Whether the drawing is in error without the resources. */
    default S externalResourcesRequired(boolean value) {
        return set(SvgAttributes.EXTERNAL_RESOURCES_REQUIRED, value);
    }
}
