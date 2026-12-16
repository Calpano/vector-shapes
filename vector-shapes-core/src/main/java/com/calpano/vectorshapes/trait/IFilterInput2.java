package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.FilterInput;

/** A step of a filter that works on two images. */
public interface IFilterInput2<S extends IElement<S>> extends IFilterInput<S> {

    /** The second image, required. Null if not set. */
    default String in2() {
        return get(SvgAttributes.IN2);
    }

    /** The second image, required. */
    default S in2(String value) {
        return set(SvgAttributes.IN2, value);
    }

    /** The second image, required. */
    default S in2(FilterInput value) {
        return set(SvgAttributes.IN2, value.keyword());
    }

    /** The second image, required. The primitive must have a {@code result} already. */
    default S in2(IFilterPrimitive<?> source) {
        return in2(References.result(source.result()));
    }
}
