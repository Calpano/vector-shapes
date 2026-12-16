package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgA;

import java.util.function.Consumer;

/** An element that can contain links. */
public interface IContainsLinks<S extends IElement<S>> extends IElement<S> {

    /** Appends {@code a} and returns it. */
    default SvgA addA() {
        return add(new SvgA());
    }

    /** Appends {@code a}, hands it to the consumer, and returns it. */
    default SvgA addA(Consumer<SvgA> consumer) {
        return add(new SvgA(), consumer);
    }

    /** Appends a link to this address and returns it. */
    default SvgA addA(String href) {
        return addA().href(href);
    }
}
