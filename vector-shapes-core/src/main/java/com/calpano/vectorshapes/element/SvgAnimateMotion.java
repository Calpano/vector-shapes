package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAnimation;
import com.calpano.vectorshapes.trait.IDescribed;
import com.calpano.vectorshapes.trait.IScripted;
import com.calpano.vectorshapes.value.SvgPathData;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Moves an element along a path over time. */
public final class SvgAnimateMotion extends SvgElement<SvgAnimateMotion>
        implements IAnimation<SvgAnimateMotion>, IDescribed<SvgAnimateMotion>, IScripted<SvgAnimateMotion> {

    public SvgAnimateMotion() {
        super("animateMotion");
    }

    @Override
    SvgAnimateMotion create() {
        return new SvgAnimateMotion();
    }

    /** The path to move along, unless there is an {@code mpath}. Null if not set. */
    public SvgPathData path() {
        return get(SvgAttributes.PATH);
    }

    /** The path to move along, unless there is an {@code mpath}. */
    public SvgAnimateMotion path(SvgPathData value) {
        return set(SvgAttributes.PATH, value);
    }

    /** The path to move along, unless there is an {@code mpath}. Read by {@link SvgPathData#of}. */
    public SvgAnimateMotion path(String value) throws IllegalArgumentException {
        return path(SvgPathData.of(value));
    }

    /** {@code auto}, {@code auto-reverse} or an angle in degrees. Null if not set. */
    public String rotate() {
        return get(SvgAttributes.MOTION_ROTATE);
    }

    /** {@code auto}, {@code auto-reverse} or an angle in degrees. */
    public SvgAnimateMotion rotate(String value) {
        return set(SvgAttributes.MOTION_ROTATE, value);
    }

    /** How far along the path to be at each of the {@code keyTimes}, 0 to 1. Null if not set. */
    public List<Double> keyPoints() {
        return get(SvgAttributes.KEY_POINTS);
    }

    /** How far along the path to be at each of the {@code keyTimes}, 0 to 1. */
    public SvgAnimateMotion keyPoints(double... values) {
        List<Double> list = new ArrayList<>();
        for (double value : values) {
            list.add(value);
        }
        return set(SvgAttributes.KEY_POINTS, list);
    }

    /** Always {@code default}. Null if not set. */
    public String origin() {
        return get(SvgAttributes.ORIGIN);
    }

    /** Always {@code default}. */
    public SvgAnimateMotion origin(String value) {
        return set(SvgAttributes.ORIGIN, value);
    }

    /** Appends {@code mpath} and returns it. */
    public SvgMpath addMpath() {
        return add(new SvgMpath());
    }

    /** Appends {@code mpath}, hands it to the consumer, and returns it. */
    public SvgMpath addMpath(Consumer<SvgMpath> consumer) {
        return add(new SvgMpath(), consumer);
    }
}
