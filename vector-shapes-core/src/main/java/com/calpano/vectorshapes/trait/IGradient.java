package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgStop;
import com.calpano.vectorshapes.value.IColor;
import com.calpano.vectorshapes.value.Keywords.GradientUnits;
import com.calpano.vectorshapes.value.Keywords.SpreadMethod;
import com.calpano.vectorshapes.value.SvgTransform;

import java.util.function.Consumer;

/**
 * A linear or radial gradient. With {@code href} to another gradient, it takes from it all attributes it does not set
 * itself, and the stops if it has none. The getters do not follow such references.
 */
public interface IGradient<S extends IElement<S>> extends IProperties<S>, IPaintServer<S>, ILinking<S>, IDescribed<S>, IAnimatable<S> {

    /** What the coordinates refer to. Null if not set. */
    default GradientUnits gradientUnits() {
        return get(SvgAttributes.GRADIENT_UNITS);
    }

    /** What the coordinates refer to. */
    default S gradientUnits(GradientUnits value) {
        return set(SvgAttributes.GRADIENT_UNITS, value);
    }

    /** How the gradient goes on beyond its ends. Null if not set. */
    default SpreadMethod spreadMethod() {
        return get(SvgAttributes.SPREAD_METHOD);
    }

    /** How the gradient goes on beyond its ends. */
    default S spreadMethod(SpreadMethod value) {
        return set(SvgAttributes.SPREAD_METHOD, value);
    }

    /** Maps the gradient's coordinates, before {@code gradientUnits} applies. Null if not set. */
    default SvgTransform gradientTransform() {
        return get(SvgAttributes.GRADIENT_TRANSFORM);
    }

    /** Maps the gradient's coordinates, before {@code gradientUnits} applies. */
    default S gradientTransform(SvgTransform value) {
        return set(SvgAttributes.GRADIENT_TRANSFORM, value);
    }

    /** Hands the current value to the consumer to change it, or a new one if not set. */
    default S gradientTransform(Consumer<SvgTransform> consumer) {
        SvgTransform value = gradientTransform();
        if (value == null) {
            value = new SvgTransform();
        }
        consumer.accept(value);
        return gradientTransform(value);
    }

    /** Appends {@code stop} and returns it. */
    default SvgStop addStop() {
        return add(new SvgStop());
    }

    /** Appends {@code stop}, hands it to the consumer, and returns it. */
    default SvgStop addStop(Consumer<SvgStop> consumer) {
        return add(new SvgStop(), consumer);
    }

    /** Appends a {@code stop} at an offset from 0 to 1 and returns it. */
    default SvgStop addStop(double offset, IColor color) {
        return addStop().offset(offset).stopColor(color);
    }

    /** Appends a {@code stop} at an offset from 0 to 1 and returns it. */
    default SvgStop addStop(double offset, String color) {
        return addStop().offset(offset).stopColor(color);
    }
}
