package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgTspan;

import java.util.function.Consumer;

/** An element that contains text, and parts of text with properties of their own. */
public interface ITextContent<S extends IElement<S>> extends ICharacterContent<S>, IContainsLinks<S> {

    /** Appends {@code tspan} and returns it. */
    default SvgTspan addTspan() {
        return add(new SvgTspan());
    }

    /** Appends {@code tspan}, hands it to the consumer, and returns it. */
    default SvgTspan addTspan(Consumer<SvgTspan> consumer) {
        return add(new SvgTspan(), consumer);
    }

    /** Appends a {@code tspan} with this text and returns it. */
    default SvgTspan addTspan(String text) {
        return addTspan().characters(text);
    }
}
