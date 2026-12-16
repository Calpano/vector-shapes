package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAttributeAnimatable;
import com.calpano.vectorshapes.trait.IFilterInput;
import com.calpano.vectorshapes.trait.IFilterPrimitive;
import com.calpano.vectorshapes.value.IColor;

import java.util.List;

/** Puts a shadow under the image. Not in SVG 1.1, but browsers have it. */
public final class SvgFeDropShadow extends SvgElement<SvgFeDropShadow>
        implements IFilterPrimitive<SvgFeDropShadow>, IFilterInput<SvgFeDropShadow>, IAttributeAnimatable<SvgFeDropShadow> {

    public SvgFeDropShadow() {
        super("feDropShadow");
    }

    @Override
    SvgFeDropShadow create() {
        return new SvgFeDropShadow();
    }

    /** The shift to the right. 2 if not set. */
    public double dx() {
        return number(SvgAttributes.DX, 2);
    }

    /** The shift to the right. */
    public SvgFeDropShadow dx(double value) {
        return set(SvgAttributes.DX, value);
    }

    /** The shift down. 2 if not set. */
    public double dy() {
        return number(SvgAttributes.DY, 2);
    }

    /** The shift down. */
    public SvgFeDropShadow dy(double value) {
        return set(SvgAttributes.DY, value);
    }

    /** How far to blur; about a third of the visible reach. One number, or one for x and one for y. Null if not set. */
    public List<Double> stdDeviation() {
        return get(SvgAttributes.STD_DEVIATION);
    }

    /** How far to blur; about a third of the visible reach. The same for x and y. */
    public SvgFeDropShadow stdDeviation(double value) {
        return set(SvgAttributes.STD_DEVIATION, List.of(value));
    }

    /** How far to blur; about a third of the visible reach. */
    public SvgFeDropShadow stdDeviation(double x, double y) {
        return set(SvgAttributes.STD_DEVIATION, List.of(x, y));
    }

    /** The color. Black if not set. Null if not set. */
    public IColor floodColor() {
        return get(SvgAttributes.FLOOD_COLOR);
    }

    /** The color. Black if not set. */
    public SvgFeDropShadow floodColor(IColor value) {
        return set(SvgAttributes.FLOOD_COLOR, value);
    }

    /** The color. Black if not set. Read by {@link IColor#of}. */
    public SvgFeDropShadow floodColor(String value) {
        return set(SvgAttributes.FLOOD_COLOR, IColor.of(value));
    }

    /** The opacity, 0 to 1. 1 if not set. Null if not set. */
    public Double floodOpacity() {
        return get(SvgAttributes.FLOOD_OPACITY);
    }

    /** The opacity, 0 to 1. 1 if not set. */
    public SvgFeDropShadow floodOpacity(double value) {
        return set(SvgAttributes.FLOOD_OPACITY, value);
    }
}
