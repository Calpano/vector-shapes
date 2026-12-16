package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgAnimate;
import com.calpano.vectorshapes.element.SvgSet;

import java.util.function.Consumer;

/** An element that can contain animations of its attributes. */
public interface IAttributeAnimatable<S extends IElement<S>> extends IElement<S> {

    /** Appends {@code animate} and returns it. */
    default SvgAnimate addAnimate() {
        return add(new SvgAnimate());
    }

    /** Appends {@code animate}, hands it to the consumer, and returns it. */
    default SvgAnimate addAnimate(Consumer<SvgAnimate> consumer) {
        return add(new SvgAnimate(), consumer);
    }

    /** Appends {@code set} and returns it. */
    default SvgSet addSet() {
        return add(new SvgSet());
    }

    /** Appends {@code set}, hands it to the consumer, and returns it. */
    default SvgSet addSet(Consumer<SvgSet> consumer) {
        return add(new SvgSet(), consumer);
    }
}
