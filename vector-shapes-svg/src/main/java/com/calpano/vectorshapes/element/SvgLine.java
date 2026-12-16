package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IShape;
import com.calpano.vectorshapes.value.SvgLength;

/** A straight line. */
public final class SvgLine extends SvgElement<SvgLine>
        implements IShape<SvgLine>, IMarked<SvgLine> {

    public SvgLine() {
        super("line");
    }

    @Override
    SvgLine create() {
        return new SvgLine();
    }

    /** The start. 0 if not set. */
    public double x1() {
        return number(SvgAttributes.X1, 0);
    }

    /** The start. */
    public SvgLine x1(double value) {
        return set(SvgAttributes.X1, value);
    }

    /** The start. */
    public SvgLine x1(SvgLength value) {
        return length(SvgAttributes.X1, value);
    }

    /** The start. 0 if not set. */
    public double y1() {
        return number(SvgAttributes.Y1, 0);
    }

    /** The start. */
    public SvgLine y1(double value) {
        return set(SvgAttributes.Y1, value);
    }

    /** The start. */
    public SvgLine y1(SvgLength value) {
        return length(SvgAttributes.Y1, value);
    }

    /** The end. 0 if not set. */
    public double x2() {
        return number(SvgAttributes.X2, 0);
    }

    /** The end. */
    public SvgLine x2(double value) {
        return set(SvgAttributes.X2, value);
    }

    /** The end. */
    public SvgLine x2(SvgLength value) {
        return length(SvgAttributes.X2, value);
    }

    /** The end. 0 if not set. */
    public double y2() {
        return number(SvgAttributes.Y2, 0);
    }

    /** The end. */
    public SvgLine y2(double value) {
        return set(SvgAttributes.Y2, value);
    }

    /** The end. */
    public SvgLine y2(SvgLength value) {
        return length(SvgAttributes.Y2, value);
    }
}
