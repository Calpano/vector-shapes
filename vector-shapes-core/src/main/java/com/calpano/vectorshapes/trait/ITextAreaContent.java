package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgTbreak;

import java.util.function.Consumer;

/** Text that may break lines. Only a {@code textArea} renders the breaks. */
public interface ITextAreaContent<S extends IElement<S>> extends ITextContent<S> {

    /** Appends {@code tbreak} and returns it. */
    default SvgTbreak addTbreak() {
        return add(new SvgTbreak());
    }

    /** Appends {@code tbreak}, hands it to the consumer, and returns it. */
    default SvgTbreak addTbreak(Consumer<SvgTbreak> consumer) {
        return add(new SvgTbreak(), consumer);
    }
}
