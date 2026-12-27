package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;

import java.util.List;

/**
 * Where the characters of {@code text} and {@code tspan} are. SVG Tiny has of this only {@code x}, {@code y} and
 * {@code rotate}, on {@code text}.
 */
public interface ITextLayout<S extends IElement<S>> extends ITextFit<S> {

    /** Where the characters start, one number for each. Null if not set. */
    default List<Double> x() {
        return get(SvgAttributes.X_LIST);
    }

    /** Where the characters start, one number for each. */
    default S x(double... values) {
        return set(SvgAttributes.X_LIST, NumberList.of(values));
    }

    /** The baselines of the characters, one number for each. Null if not set. */
    default List<Double> y() {
        return get(SvgAttributes.Y_LIST);
    }

    /** The baselines of the characters, one number for each. */
    default S y(double... values) {
        return set(SvgAttributes.Y_LIST, NumberList.of(values));
    }

    /** How far the characters move right from where they would be, one number for each. Null if not set. */
    default List<Double> dx() {
        return get(SvgAttributes.DX_LIST);
    }

    /** How far the characters move right from where they would be, one number for each. */
    default S dx(double... values) {
        return set(SvgAttributes.DX_LIST, NumberList.of(values));
    }

    /** How far the characters move down from where they would be, one number for each. Null if not set. */
    default List<Double> dy() {
        return get(SvgAttributes.DY_LIST);
    }

    /** How far the characters move down from where they would be, one number for each. */
    default S dy(double... values) {
        return set(SvgAttributes.DY_LIST, NumberList.of(values));
    }

    /** The rotation of the characters in degrees; the last number counts for the rest. Null if not set. */
    default List<Double> rotate() {
        return get(SvgAttributes.ROTATE);
    }

    /** The rotation of the characters in degrees; the last number counts for the rest. */
    default S rotate(double... values) {
        return set(SvgAttributes.ROTATE, NumberList.of(values));
    }
}
