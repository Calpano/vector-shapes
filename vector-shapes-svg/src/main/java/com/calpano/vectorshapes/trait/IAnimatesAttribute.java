package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.AttributeType;

/** An animation of one attribute or property. */
public interface IAnimatesAttribute<S extends IElement<S>> extends IElement<S> {

    /** The attribute to animate. Null if not set. */
    default String attributeName() {
        return get(SvgAttributes.ATTRIBUTE_NAME);
    }

    /** The attribute to animate. */
    default S attributeName(String value) {
        return set(SvgAttributes.ATTRIBUTE_NAME, value);
    }

    /** Where to look for it. Null if not set. */
    default AttributeType attributeType() {
        return get(SvgAttributes.ATTRIBUTE_TYPE);
    }

    /** Where to look for it. */
    default S attributeType(AttributeType value) {
        return set(SvgAttributes.ATTRIBUTE_TYPE, value);
    }
}
