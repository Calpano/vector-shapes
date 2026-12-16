package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgFeDistantLight;
import com.calpano.vectorshapes.element.SvgFePointLight;
import com.calpano.vectorshapes.element.SvgFeSpotLight;
import com.calpano.vectorshapes.value.IColor;

import java.util.List;
import java.util.function.Consumer;

/** A step of a filter that lights an image, with its alpha as height. It needs one light source. */
public interface ILighting<S extends IElement<S>> extends IFilterPrimitive<S>, IFilterInput<S>, IAttributeAnimatable<S> {

    /** The color of the light. White if not set. Null if not set. */
    default IColor lightingColor() {
        return get(SvgAttributes.LIGHTING_COLOR);
    }

    /** The color of the light. White if not set. */
    default S lightingColor(IColor value) {
        return set(SvgAttributes.LIGHTING_COLOR, value);
    }

    /** The color of the light. White if not set. Read by {@link IColor#of}. */
    default S lightingColor(String value) {
        return set(SvgAttributes.LIGHTING_COLOR, IColor.of(value));
    }

    /** The height where alpha is 1. 1 if not set. */
    default double surfaceScale() {
        return number(SvgAttributes.SURFACE_SCALE, 1);
    }

    /** The height where alpha is 1. */
    default S surfaceScale(double value) {
        return set(SvgAttributes.SURFACE_SCALE, value);
    }

    /** The size of a pixel to calculate with, in the filter's units. One number, or one for x and one for y. Null if not set. */
    default List<Double> kernelUnitLength() {
        return get(SvgAttributes.KERNEL_UNIT_LENGTH);
    }

    /** The size of a pixel to calculate with, in the filter's units. The same for x and y. */
    default S kernelUnitLength(double value) {
        return set(SvgAttributes.KERNEL_UNIT_LENGTH, List.of(value));
    }

    /** The size of a pixel to calculate with, in the filter's units. */
    default S kernelUnitLength(double x, double y) {
        return set(SvgAttributes.KERNEL_UNIT_LENGTH, List.of(x, y));
    }

    /** Appends {@code feDistantLight} and returns it. */
    default SvgFeDistantLight addFeDistantLight() {
        return add(new SvgFeDistantLight());
    }

    /** Appends {@code feDistantLight}, hands it to the consumer, and returns it. */
    default SvgFeDistantLight addFeDistantLight(Consumer<SvgFeDistantLight> consumer) {
        return add(new SvgFeDistantLight(), consumer);
    }

    /** Appends {@code fePointLight} and returns it. */
    default SvgFePointLight addFePointLight() {
        return add(new SvgFePointLight());
    }

    /** Appends {@code fePointLight}, hands it to the consumer, and returns it. */
    default SvgFePointLight addFePointLight(Consumer<SvgFePointLight> consumer) {
        return add(new SvgFePointLight(), consumer);
    }

    /** Appends {@code feSpotLight} and returns it. */
    default SvgFeSpotLight addFeSpotLight() {
        return add(new SvgFeSpotLight());
    }

    /** Appends {@code feSpotLight}, hands it to the consumer, and returns it. */
    default SvgFeSpotLight addFeSpotLight(Consumer<SvgFeSpotLight> consumer) {
        return add(new SvgFeSpotLight(), consumer);
    }
}
