package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgHandler;

import java.util.function.Consumer;

/** An element that can contain event handlers. */
public interface IScripted<S extends IElement<S>> extends IElement<S> {

    /** Appends {@code handler} and returns it. */
    default SvgHandler addHandler() {
        return add(new SvgHandler());
    }

    /** Appends {@code handler}, hands it to the consumer, and returns it. */
    default SvgHandler addHandler(Consumer<SvgHandler> consumer) {
        return add(new SvgHandler(), consumer);
    }
}
