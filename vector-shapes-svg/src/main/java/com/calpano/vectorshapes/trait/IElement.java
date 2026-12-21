package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttribute;
import com.calpano.vectorshapes.element.SvgNode;
import com.calpano.vectorshapes.value.SvgLength;

import java.util.function.Consumer;

/**
 * What every element can do, whatever its tag: attributes by {@link SvgAttribute}, and children.
 * The other interfaces of this package build the named accessors on it.
 *
 * @param <S> the element's own class, returned by all setters
 */
public interface IElement<S extends IElement<S>> {

    /** This element. */
    S self();

    /**
     * The attribute's typed value, or null if it is not set, or set by {@link #raw} or {@link #inherit}, or to a
     * length that is no fixed number of user units, such as 50%.
     */
    <T> T get(SvgAttribute<T> attribute);

    /**
     * Sets an attribute; null removes it.
     *
     * @throws IllegalArgumentException if the value has a number that SVG cannot express
     */
    <T> S set(SvgAttribute<T> attribute, T value) throws IllegalArgumentException;

    /**
     * Sets an attribute to a length with a unit; null removes it.
     *
     * @throws IllegalArgumentException if it is an attribute that takes no unit
     */
    S length(SvgAttribute<Double> attribute, SvgLength value) throws IllegalArgumentException;

    /** The attribute's number with its unit, or null if it is not set, or set by {@link #raw} or {@link #inherit}. */
    SvgLength length(SvgAttribute<Double> attribute);

    /** Sets an attribute to literal text, for what its type cannot say. XML escaping is still done. */
    S raw(SvgAttribute<?> attribute, String text);

    /** The attribute as text, typed or raw, with numbers as the model writes them; null if it is not set. */
    String textOf(SvgAttribute<?> attribute);

    /** Whether the attribute is set, in any way. */
    boolean has(SvgAttribute<?> attribute);

    /** Removes an attribute. */
    S unset(SvgAttribute<?> attribute);

    /** Appends a node, taking it from its old parent if it has one, and returns it. */
    <N extends SvgNode> N add(N child);

    /** Takes the property's value from the parent element. */
    default S inherit(SvgAttribute<?> attribute) {
        return raw(attribute, "inherit");
    }

    /** Appends a node, hands it to the consumer, and returns it. */
    default <N extends SvgNode> N add(N child, Consumer<? super N> consumer) {
        add(child);
        consumer.accept(child);
        return child;
    }

    /** The attribute's number, or what the specification assumes without it, its lacuna value. Like {@link #get}. */
    default double number(SvgAttribute<Double> attribute, double lacuna) {
        Double value = get(attribute);
        return value == null ? lacuna : value;
    }
}
