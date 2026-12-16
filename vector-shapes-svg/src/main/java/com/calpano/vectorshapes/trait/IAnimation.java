package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.Accumulate;
import com.calpano.vectorshapes.value.Keywords.Additive;
import com.calpano.vectorshapes.value.Keywords.CalcMode;

import java.util.ArrayList;
import java.util.List;

/** An animation that moves through values. */
public interface IAnimation<S extends IElement<S>> extends IConditional<S>, ILinking<S>, ITimed<S> {

    /** The first value. Null if not set. */
    default String from() {
        return get(SvgAttributes.FROM);
    }

    /** The first value. */
    default S from(String value) {
        return set(SvgAttributes.FROM, value);
    }

    /** The last value. Null if not set. */
    default String to() {
        return get(SvgAttributes.TO);
    }

    /** The last value. */
    default S to(String value) {
        return set(SvgAttributes.TO, value);
    }

    /** The difference between the first and the last value. Null if not set. */
    default String by() {
        return get(SvgAttributes.BY);
    }

    /** The difference between the first and the last value. */
    default S by(String value) {
        return set(SvgAttributes.BY, value);
    }

    /** All values, instead of from, to and by. Null if not set. */
    default List<String> values() {
        return get(SvgAttributes.VALUES);
    }

    /** All values, instead of from, to and by. */
    default S values(String... values) {
        return set(SvgAttributes.VALUES, List.of(values));
    }

    /** How values are interpolated. Null if not set. */
    default CalcMode calcMode() {
        return get(SvgAttributes.CALC_MODE);
    }

    /** How values are interpolated. */
    default S calcMode(CalcMode value) {
        return set(SvgAttributes.CALC_MODE, value);
    }

    /** When each of the values is reached, 0 to 1. Null if not set. */
    default List<Double> keyTimes() {
        return get(SvgAttributes.KEY_TIMES);
    }

    /** When each of the values is reached, 0 to 1. */
    default S keyTimes(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.KEY_TIMES, list);
    }

    /** The pace between the values, as Bézier control points. Null if not set. */
    default String keySplines() {
        return get(SvgAttributes.KEY_SPLINES);
    }

    /** The pace between the values, as Bézier control points. */
    default S keySplines(String value) {
        return set(SvgAttributes.KEY_SPLINES, value);
    }

    /** Whether to add to the underlying value. Null if not set. */
    default Additive additive() {
        return get(SvgAttributes.ADDITIVE);
    }

    /** Whether to add to the underlying value. */
    default S additive(Additive value) {
        return set(SvgAttributes.ADDITIVE, value);
    }

    /** Whether each repetition builds on the one before. Null if not set. */
    default Accumulate accumulate() {
        return get(SvgAttributes.ACCUMULATE);
    }

    /** Whether each repetition builds on the one before. */
    default S accumulate(Accumulate value) {
        return set(SvgAttributes.ACCUMULATE, value);
    }
}
