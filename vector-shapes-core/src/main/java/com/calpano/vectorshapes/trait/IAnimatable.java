package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.element.SvgAnimateColor;
import com.calpano.vectorshapes.element.SvgAnimateMotion;
import com.calpano.vectorshapes.element.SvgAnimateTransform;
import com.calpano.vectorshapes.element.SvgDiscard;

import java.util.function.Consumer;

/** An element that can contain its own animations. */
public interface IAnimatable<S extends IElement<S>> extends IAttributeAnimatable<S> {

    /** Appends {@code animateColor} and returns it. */
    default SvgAnimateColor addAnimateColor() {
        return add(new SvgAnimateColor());
    }

    /** Appends {@code animateColor}, hands it to the consumer, and returns it. */
    default SvgAnimateColor addAnimateColor(Consumer<SvgAnimateColor> consumer) {
        return add(new SvgAnimateColor(), consumer);
    }

    /** Appends {@code animateMotion} and returns it. */
    default SvgAnimateMotion addAnimateMotion() {
        return add(new SvgAnimateMotion());
    }

    /** Appends {@code animateMotion}, hands it to the consumer, and returns it. */
    default SvgAnimateMotion addAnimateMotion(Consumer<SvgAnimateMotion> consumer) {
        return add(new SvgAnimateMotion(), consumer);
    }

    /** Appends {@code animateTransform} and returns it. */
    default SvgAnimateTransform addAnimateTransform() {
        return add(new SvgAnimateTransform());
    }

    /** Appends {@code animateTransform}, hands it to the consumer, and returns it. */
    default SvgAnimateTransform addAnimateTransform(Consumer<SvgAnimateTransform> consumer) {
        return add(new SvgAnimateTransform(), consumer);
    }

    /** Appends {@code discard} and returns it. */
    default SvgDiscard addDiscard() {
        return add(new SvgDiscard());
    }

    /** Appends {@code discard}, hands it to the consumer, and returns it. */
    default SvgDiscard addDiscard(Consumer<SvgDiscard> consumer) {
        return add(new SvgDiscard(), consumer);
    }
}
