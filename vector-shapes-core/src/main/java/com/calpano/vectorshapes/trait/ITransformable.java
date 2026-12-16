package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.function.Consumer;

/** An element that can be moved, scaled, rotated and skewed. */
public interface ITransformable<S extends IElement<S>> extends IElement<S> {

    /** Maps the element's coordinates to its parent's. Null if not set. */
    default SvgTransform transform() {
        return get(SvgAttributes.TRANSFORM);
    }

    /** Maps the element's coordinates to its parent's. */
    default S transform(SvgTransform value) {
        return set(SvgAttributes.TRANSFORM, value);
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    default S transform(Consumer<SvgTransform> consumer) {
        SvgTransform value = get(SvgAttributes.TRANSFORM);
        if (value == null) {
            value = new SvgTransform();
        }
        consumer.accept(value);
        return set(SvgAttributes.TRANSFORM, value);
    }
}
