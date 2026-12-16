package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.FilterInput;

/** A step of a filter that works on an image. */
public interface IFilterInput<S extends IElement<S>> extends IElement<S> {

    /** The image to work on: the {@code result} of an earlier step or a {@link FilterInput}. Without it, that of the step before counts. Null if not set. */
    default String in() {
        return get(SvgAttributes.IN);
    }

    /** The image to work on: the {@code result} of an earlier step or a {@link FilterInput}. Without it, that of the step before counts. */
    default S in(String value) {
        return set(SvgAttributes.IN, value);
    }

    /** The image to work on: the {@code result} of an earlier step or a {@link FilterInput}. Without it, that of the step before counts. */
    default S in(FilterInput value) {
        return set(SvgAttributes.IN, value.keyword());
    }

    /** The image to work on: the {@code result} of an earlier step or a {@link FilterInput}. Without it, that of the step before counts. The primitive must have a {@code result} already. */
    default S in(IFilterPrimitive<?> source) {
        return in(References.result(source.result()));
    }
}
