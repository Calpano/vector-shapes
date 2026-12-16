package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.TransferType;

import java.util.ArrayList;
import java.util.List;

/** A function that changes one channel. */
public interface ITransferFunction<S extends IElement<S>> extends IAttributeAnimatable<S> {

    /** The kind of function, required. Null if not set. */
    default TransferType type() {
        return get(SvgAttributes.TRANSFER_TYPE);
    }

    /** The kind of function, required. */
    default S type(TransferType value) {
        return set(SvgAttributes.TRANSFER_TYPE, value);
    }

    /** The values of a {@code table} or {@code discrete} function. Null if not set. */
    default List<Double> tableValues() {
        return get(SvgAttributes.TABLE_VALUES);
    }

    /** The values of a {@code table} or {@code discrete} function. */
    default S tableValues(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.TABLE_VALUES, list);
    }

    /** The slope of a {@code linear} function. 1 if not set. */
    default double slope() {
        return number(SvgAttributes.SLOPE, 1);
    }

    /** The slope of a {@code linear} function. */
    default S slope(double value) {
        return set(SvgAttributes.SLOPE, value);
    }

    /** What a {@code linear} function adds. 0 if not set. */
    default double intercept() {
        return number(SvgAttributes.INTERCEPT, 0);
    }

    /** What a {@code linear} function adds. */
    default S intercept(double value) {
        return set(SvgAttributes.INTERCEPT, value);
    }

    /** The factor of a {@code gamma} function. 1 if not set. */
    default double amplitude() {
        return number(SvgAttributes.AMPLITUDE, 1);
    }

    /** The factor of a {@code gamma} function. */
    default S amplitude(double value) {
        return set(SvgAttributes.AMPLITUDE, value);
    }

    /** The exponent of a {@code gamma} function. 1 if not set. */
    default double exponent() {
        return number(SvgAttributes.EXPONENT, 1);
    }

    /** The exponent of a {@code gamma} function. */
    default S exponent(double value) {
        return set(SvgAttributes.EXPONENT, value);
    }

    /** What a {@code gamma} function adds. 0 if not set. */
    default double offset() {
        return number(SvgAttributes.OFFSET, 0);
    }

    /** What a {@code gamma} function adds. */
    default S offset(double value) {
        return set(SvgAttributes.OFFSET, value);
    }
}
