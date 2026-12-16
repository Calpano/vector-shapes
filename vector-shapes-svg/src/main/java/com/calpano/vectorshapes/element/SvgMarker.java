package com.calpano.vectorshapes.element;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.trait.IAspectRatio;
import com.calpano.vectorshapes.trait.IContainer;
import com.calpano.vectorshapes.trait.IExternal;
import com.calpano.vectorshapes.trait.IMarked;
import com.calpano.vectorshapes.trait.IProperties;
import com.calpano.vectorshapes.trait.IViewBox;
import com.calpano.vectorshapes.value.Keywords.MarkerUnits;
import com.calpano.vectorshapes.value.Keywords.Overflow;
import com.calpano.vectorshapes.value.SvgLength;
import com.calpano.vectorshapes.value.SvgOrient;

/** A symbol at the points of the outlines that refer to it by {@code markerStart}, {@code markerMid} or {@code markerEnd}: arrow heads, for instance. */
public final class SvgMarker extends SvgElement<SvgMarker>
        implements IExternal<SvgMarker>, IProperties<SvgMarker>, IMarked<SvgMarker>, IViewBox<SvgMarker>, IAspectRatio<SvgMarker>, IContainer<SvgMarker> {

    public SvgMarker() {
        super("marker");
    }

    @Override
    SvgMarker create() {
        return new SvgMarker();
    }

    /** The place in the marker that is put on the point. 0 if not set. */
    public double refX() {
        return number(SvgAttributes.REF_X, 0);
    }

    /** The place in the marker that is put on the point. */
    public SvgMarker refX(double value) {
        return set(SvgAttributes.REF_X, value);
    }

    /** The place in the marker that is put on the point. */
    public SvgMarker refX(SvgLength value) {
        return length(SvgAttributes.REF_X, value);
    }

    /** The place in the marker that is put on the point. 0 if not set. */
    public double refY() {
        return number(SvgAttributes.REF_Y, 0);
    }

    /** The place in the marker that is put on the point. */
    public SvgMarker refY(double value) {
        return set(SvgAttributes.REF_Y, value);
    }

    /** The place in the marker that is put on the point. */
    public SvgMarker refY(SvgLength value) {
        return length(SvgAttributes.REF_Y, value);
    }

    /** The width. 3 if not set. */
    public double markerWidth() {
        return number(SvgAttributes.MARKER_WIDTH, 3);
    }

    /** The width. */
    public SvgMarker markerWidth(double value) {
        return set(SvgAttributes.MARKER_WIDTH, value);
    }

    /** The width. */
    public SvgMarker markerWidth(SvgLength value) {
        return length(SvgAttributes.MARKER_WIDTH, value);
    }

    /** The height. 3 if not set. */
    public double markerHeight() {
        return number(SvgAttributes.MARKER_HEIGHT, 3);
    }

    /** The height. */
    public SvgMarker markerHeight(double value) {
        return set(SvgAttributes.MARKER_HEIGHT, value);
    }

    /** The height. */
    public SvgMarker markerHeight(SvgLength value) {
        return length(SvgAttributes.MARKER_HEIGHT, value);
    }

    /** What the size refers to. The stroke width if not set. Null if not set. */
    public MarkerUnits markerUnits() {
        return get(SvgAttributes.MARKER_UNITS);
    }

    /** What the size refers to. The stroke width if not set. */
    public SvgMarker markerUnits(MarkerUnits value) {
        return set(SvgAttributes.MARKER_UNITS, value);
    }

    /** The direction. Not turned if not set. Null if not set. */
    public SvgOrient orient() {
        return get(SvgAttributes.ORIENT);
    }

    /** The direction. Not turned if not set. */
    public SvgMarker orient(SvgOrient value) {
        return set(SvgAttributes.ORIENT, value);
    }

    /** Whether content is shown beyond the edges. It is not if not set. Null if not set. */
    public Overflow overflow() {
        return get(SvgAttributes.OVERFLOW);
    }

    /** Whether content is shown beyond the edges. It is not if not set. */
    public SvgMarker overflow(Overflow value) {
        return set(SvgAttributes.OVERFLOW, value);
    }

    /** The place in the marker that is put on the point. */
    public SvgMarker ref(double x, double y) {
        return refX(x).refY(y);
    }

    /** The size, in units of the stroke width unless {@code markerUnits} says otherwise. */
    public SvgMarker size(double width, double height) {
        return markerWidth(width).markerHeight(height);
    }
}
