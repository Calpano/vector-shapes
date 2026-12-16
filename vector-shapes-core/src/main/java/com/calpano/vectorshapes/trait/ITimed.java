package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.value.Keywords.Restart;
import com.calpano.vectorshapes.value.Keywords.TimingFill;
import com.calpano.vectorshapes.write.SvgNumberFormat;

/** An element that happens in time. */
public interface ITimed<S extends IElement<S>> extends IElement<S> {

    /** When it starts, like {@code 2s}, {@code button.click} or {@code other.end+1s}. Null if not set. */
    default String begin() {
        return get(SvgAttributes.BEGIN);
    }

    /** When it starts, like {@code 2s}, {@code button.click} or {@code other.end+1s}. */
    default S begin(String value) {
        return set(SvgAttributes.BEGIN, value);
    }

    /** How long it takes, like {@code 2.5s} or {@code indefinite}. Null if not set. */
    default String dur() {
        return get(SvgAttributes.DUR);
    }

    /** How long it takes, like {@code 2.5s} or {@code indefinite}. */
    default S dur(String value) {
        return set(SvgAttributes.DUR, value);
    }

    /** When it ends at the latest. Null if not set. */
    default String end() {
        return get(SvgAttributes.END);
    }

    /** When it ends at the latest. */
    default S end(String value) {
        return set(SvgAttributes.END, value);
    }

    /** The shortest active time. Null if not set. */
    default String min() {
        return get(SvgAttributes.MIN);
    }

    /** The shortest active time. */
    default S min(String value) {
        return set(SvgAttributes.MIN, value);
    }

    /** The longest active time. Null if not set. */
    default String max() {
        return get(SvgAttributes.MAX);
    }

    /** The longest active time. */
    default S max(String value) {
        return set(SvgAttributes.MAX, value);
    }

    /** When it may start again. Null if not set. */
    default Restart restart() {
        return get(SvgAttributes.RESTART);
    }

    /** When it may start again. */
    default S restart(Restart value) {
        return set(SvgAttributes.RESTART, value);
    }

    /** How often it runs, a number or {@code indefinite}. Null if not set. */
    default String repeatCount() {
        return get(SvgAttributes.REPEAT_COUNT);
    }

    /** How often it runs, a number or {@code indefinite}. */
    default S repeatCount(String value) {
        return set(SvgAttributes.REPEAT_COUNT, value);
    }

    /** For how long it repeats. Null if not set. */
    default String repeatDur() {
        return get(SvgAttributes.REPEAT_DUR);
    }

    /** For how long it repeats. */
    default S repeatDur(String value) {
        return set(SvgAttributes.REPEAT_DUR, value);
    }

    /** What remains after the end. Null if not set. */
    default TimingFill fill() {
        return get(SvgAttributes.TIMING_FILL);
    }

    /** What remains after the end. */
    default S fill(TimingFill value) {
        return set(SvgAttributes.TIMING_FILL, value);
    }

    /** How long it takes, in seconds. */
    default S dur(double seconds) {
        return dur(SvgNumberFormat.DEFAULT.format(seconds) + "s");
    }

    /** How often it runs; may be a fraction. */
    default S repeatCount(double count) {
        return repeatCount(SvgNumberFormat.DEFAULT.format(count));
    }
}
