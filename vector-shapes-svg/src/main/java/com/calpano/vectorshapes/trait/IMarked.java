package com.calpano.vectorshapes.trait;

import com.calpano.vectorshapes.attribute.SvgAttributes;
import com.calpano.vectorshapes.element.SvgMarker;

/** An element whose outline can have markers, or that hands them down to outlines in it. */
public interface IMarked<S extends IElement<S>> extends IElement<S> {

    /** The marker at the first point, as {@code url(#id)}. Null if not set. */
    default String markerStart() {
        return get(SvgAttributes.MARKER_START);
    }

    /** The marker at the first point, as {@code url(#id)}. */
    default S markerStart(String value) {
        return set(SvgAttributes.MARKER_START, value);
    }

    /** The marker at the first point, as {@code url(#id)}. The target must have an id already. */
    default S markerStart(SvgMarker target) {
        return markerStart(References.url(target.id()));
    }

    /** The marker at all points but the first and last, as {@code url(#id)}. Null if not set. */
    default String markerMid() {
        return get(SvgAttributes.MARKER_MID);
    }

    /** The marker at all points but the first and last, as {@code url(#id)}. */
    default S markerMid(String value) {
        return set(SvgAttributes.MARKER_MID, value);
    }

    /** The marker at all points but the first and last, as {@code url(#id)}. The target must have an id already. */
    default S markerMid(SvgMarker target) {
        return markerMid(References.url(target.id()));
    }

    /** The marker at the last point, as {@code url(#id)}. Null if not set. */
    default String markerEnd() {
        return get(SvgAttributes.MARKER_END);
    }

    /** The marker at the last point, as {@code url(#id)}. */
    default S markerEnd(String value) {
        return set(SvgAttributes.MARKER_END, value);
    }

    /** The marker at the last point, as {@code url(#id)}. The target must have an id already. */
    default S markerEnd(SvgMarker target) {
        return markerEnd(References.url(target.id()));
    }
}
