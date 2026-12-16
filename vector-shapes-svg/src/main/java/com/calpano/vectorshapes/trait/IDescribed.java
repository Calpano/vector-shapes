package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgSwitch;

import java.util.function.Consumer;

/** An element that can be described, with a {@code switch} between descriptions. */
public interface IDescribed<S extends IElement<S>> extends IDocumented<S> {

    /** Appends {@code switch} and returns it. */
    default SvgSwitch addSwitch() {
        return add(new SvgSwitch());
    }

    /** Appends {@code switch}, hands it to the consumer, and returns it. */
    default SvgSwitch addSwitch(Consumer<SvgSwitch> consumer) {
        return add(new SvgSwitch(), consumer);
    }
}
